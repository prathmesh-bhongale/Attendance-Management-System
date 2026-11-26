
import { useState, useRef, useEffect, useCallback } from 'react'
import axios from 'axios'
import './App.css'

const API = 'http://localhost:8080/api'

function getLocalDate() {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function getCurrentMonth() {
  return getLocalDate().slice(0, 7)
}

function formatTime(time) {
  if (!time) return '--'
  return String(time).slice(0, 5)
}

function formatDate(date) {
  if (!date) return '--'
  return new Date(`${date}T00:00:00`).toLocaleDateString()
}

function App() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [user, setUser] = useState(null)
  const [token, setToken] = useState('')
  const [employee, setEmployee] = useState(null)

  const [cameraOpen, setCameraOpen] = useState(false)
  const [attendanceMessage, setAttendanceMessage] = useState('')
  const [attendanceLoading, setAttendanceLoading] = useState(false)

  // Attendance Dashboard states
  const [attendanceRecords, setAttendanceRecords] = useState([])
  const [monthlyRecords, setMonthlyRecords] = useState([])
  const [historyLoading, setHistoryLoading] = useState(false)
  const [historyError, setHistoryError] = useState('')
  const [selectedMonth, setSelectedMonth] = useState(getCurrentMonth())

  // Admin dashboard states
  const [allAttendance, setAllAttendance] = useState([])
  const [adminLoading, setAdminLoading] = useState(false)
  const [adminError, setAdminError] = useState('')
  const [adminMonth, setAdminMonth] = useState(getCurrentMonth())

  const videoRef = useRef(null)
  const streamRef = useRef(null)

  // Login
  const handleLogin = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')

    try {
      const response = await axios.post(
        `${API}/auth/login`,
        { username, password }
      )

      const loginToken = response.data.token

      setToken(loginToken)
      setUser(response.data)

      // Testing Employee ID = 4
      try {
        const employeeResponse = await axios.get(
          `${API}/employees/4`,
          {
            headers: {
              Authorization: `Bearer ${loginToken}`
            }
          }
        )

        setEmployee(employeeResponse.data)
      } catch (employeeError) {
        console.error('Employee loading error:', employeeError)

        setEmployee({
          employeeId: 4,
          employeeCode: 'EMP002',
          fullName: 'Rahul Patil',
          email: 'rahul@example.com'
        })
      }
    } catch (err) {
      console.error(err)

      setError(
        err.response?.data?.message ||
        'Login failed. Please check username and password.'
      )

      setUser(null)
      setToken('')
      setEmployee(null)
    } finally {
      setLoading(false)
    }
  }

  // Load Attendance History and Monthly Report
  const loadAttendance = useCallback(async () => {
    if (!token || !employee?.employeeId) return

    setHistoryLoading(true)
    setHistoryError('')

    const headers = {
      Authorization: `Bearer ${token}`
    }

    try {
      const [historyResponse, monthlyResponse] = await Promise.all([
        axios.get(
          `${API}/attendance/employee/${employee.employeeId}`,
          { headers }
        ),
        axios.get(
          `${API}/attendance/monthly/${employee.employeeId}/${selectedMonth.split('-')[0]}/${Number(selectedMonth.split('-')[1])}`,
          { headers }
        )
      ])

      setAttendanceRecords(historyResponse.data || [])
      setMonthlyRecords(monthlyResponse.data || [])
    } catch (err) {
      console.error('Attendance history error:', err)
      setHistoryError(
        'Unable to load attendance history. Please try again.'
      )
    } finally {
      setHistoryLoading(false)
    }
  }, [token, employee, selectedMonth])

  useEffect(() => {
    loadAttendance()
  }, [loadAttendance])

  // Load all employees' attendance for Admin Dashboard
  const loadAllAttendance = useCallback(async () => {
    if (!token) return

    setAdminLoading(true)
    setAdminError('')

    try {
      const response = await axios.get(`${API}/attendance`, {
        headers: {
          Authorization: `Bearer ${token}`
        }
      })

      setAllAttendance(Array.isArray(response.data) ? response.data : [])
    } catch (err) {
      console.error('Admin attendance loading error:', err)
      setAdminError(
        err.response?.data?.message ||
        'Unable to load all attendance records. Check that the admin API access is enabled.'
      )
    } finally {
      setAdminLoading(false)
    }
  }, [token])

  useEffect(() => {
    if (user?.role?.toUpperCase() === 'ADMIN') {
      loadAllAttendance()
    }
  }, [user, loadAllAttendance])

  // Open Camera
  const openCamera = async () => {
    try {
      setAttendanceMessage('')

      const stream = await navigator.mediaDevices.getUserMedia({
        video: true,
        audio: false
      })

      streamRef.current = stream
      setCameraOpen(true)
    } catch (err) {
      console.error(err)
      setAttendanceMessage(
        'Unable to access camera. Please allow camera permission.'
      )
    }
  }

  // Attach camera stream after video renders
  useEffect(() => {
    if (cameraOpen && videoRef.current && streamRef.current) {
      videoRef.current.srcObject = streamRef.current
    }
  }, [cameraOpen])

  // Stop Camera
  const stopCamera = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(track => track.stop())
      streamRef.current = null
    }

    if (videoRef.current) {
      videoRef.current.srcObject = null
    }

    setCameraOpen(false)
  }

  // Face Recognition and Check-in
  const handleFaceCheckIn = async () => {
    if (!videoRef.current || !cameraOpen) {
      setAttendanceMessage('Please start the camera first.')
      return
    }

    const video = videoRef.current

    if (!video.videoWidth || !video.videoHeight) {
      setAttendanceMessage(
        'Camera is starting. Please wait and try again.'
      )
      return
    }

    setAttendanceLoading(true)
    setAttendanceMessage('Recognizing face...')

    try {
      const canvas = document.createElement('canvas')
      canvas.width = video.videoWidth
      canvas.height = video.videoHeight

      const context = canvas.getContext('2d')
      context.drawImage(video, 0, 0, canvas.width, canvas.height)

      const blob = await new Promise(resolve => {
        canvas.toBlob(resolve, 'image/jpeg', 0.9)
      })

      if (!blob) {
        throw new Error('Unable to capture image')
      }

      const formData = new FormData()
      formData.append('image', blob, 'face.jpg')

      const response = await axios.post(
        `${API}/face-recognition/recognize-check-in`,
        formData,
        {
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      )

      setAttendanceMessage(
        response.data.message || 'Check-in successful!'
      )

      // Refresh attendance after check-in
      await loadAttendance()
    } catch (err) {
      console.error(err)

      setAttendanceMessage(
        typeof err.response?.data === 'string'
          ? err.response.data
          : err.response?.data?.message ||
            'Face recognition failed. Please try again.'
      )
    } finally {
      setAttendanceLoading(false)
    }
  }

  // Check-out
  const handleCheckOut = async () => {
    if (!employee?.employeeId) {
      setAttendanceMessage('Employee information is not available.')
      return
    }

    setAttendanceLoading(true)
    setAttendanceMessage('Processing check-out...')

    try {
      const response = await axios.put(
        `${API}/attendance/check-out/${employee.employeeId}`,
        {},
        {
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      )

      setAttendanceMessage(
        response.data.message || 'Check-out successful!'
      )

      // Refresh attendance after check-out
      await loadAttendance()
    } catch (err) {
      console.error(err)

      setAttendanceMessage(
        typeof err.response?.data === 'string'
          ? err.response.data
          : err.response?.data?.message ||
            'Check-out failed. Please try again.'
      )
    } finally {
      setAttendanceLoading(false)
    }
  }

  // Logout
  const handleLogout = () => {
    stopCamera()

    setUser(null)
    setToken('')
    setEmployee(null)
    setUsername('')
    setPassword('')
    setAttendanceMessage('')
    setAttendanceRecords([])
    setMonthlyRecords([])
    setAllAttendance([])
    setAdminError('')
    setError('')
    setHistoryError('')
  }

  // Cleanup camera on unmount
  useEffect(() => {
    return () => {
      if (streamRef.current) {
        streamRef.current.getTracks().forEach(track => track.stop())
      }
    }
  }, [])

  // Today's Attendance
  const today = getLocalDate()

  const todayAttendance = attendanceRecords.find(
    record => record.attendanceDate === today
  )

  const todayStatus = todayAttendance?.status || 'Not Marked'

  // Monthly calculations
  const monthlyWorkingHours = monthlyRecords.reduce(
    (total, record) => total + (Number(record.workingHours) || 0),
    0
  )

  const monthlyPresentDays = monthlyRecords.filter(
    record =>
      record.status?.toLowerCase() === 'present' ||
      record.checkInTime
  ).length

  // Admin Dashboard
  const adminMonthRecords = allAttendance.filter(record =>
    String(record.attendanceDate || '').startsWith(adminMonth)
  )

  const adminPresentDays = adminMonthRecords.filter(record =>
    String(record.status || '').toLowerCase() === 'present' || record.checkInTime
  ).length

  const adminEmployeeCount = new Set(
    adminMonthRecords.map(record => record.employeeId).filter(id => id != null)
  ).size

  const adminTotalHours = adminMonthRecords.reduce(
    (total, record) => total + (Number(record.workingHours) || 0),
    0
  )

  if (user?.role?.toUpperCase() === 'ADMIN') {
    return (
      <div className="dashboard-container">
        <header className="dashboard-header">
          <h1>Attendance Management System</h1>
          <button onClick={handleLogout}>Logout</button>
        </header>

        <main className="dashboard-content">
          <section className="welcome-section">
            <h2>Welcome, {user.username}</h2>
            <p>Admin Dashboard</p>
          </section>

          <section className="employee-card">
            <h3>Attendance Overview</h3>
            <label>
              Select Month:{' '}
              <input
                type="month"
                value={adminMonth}
                onChange={e => setAdminMonth(e.target.value)}
              />
            </label>

            <div className="attendance-summary">
              <p><strong>Attendance Records:</strong> {adminMonthRecords.length}</p>
              <p><strong>Employees with Records:</strong> {adminEmployeeCount}</p>
              <p><strong>Present Records:</strong> {adminPresentDays}</p>
              <p><strong>Total Working Hours:</strong> {adminTotalHours.toFixed(2)} hrs</p>
            </div>

            <button onClick={loadAllAttendance} disabled={adminLoading}>
              {adminLoading ? 'Refreshing...' : 'Refresh All Attendance'}
            </button>
          </section>

          <section className="employee-card">
            <h3>All Employees Attendance</h3>

            {adminError && <p className="error-message">{adminError}</p>}

            {adminLoading ? (
              <p>Loading all attendance records...</p>
            ) : adminMonthRecords.length === 0 ? (
              <p>No attendance records found for this month.</p>
            ) : (
              <div className="attendance-table-wrapper">
                <table className="attendance-table">
                  <thead>
                    <tr>
                      <th>Employee ID</th>
                      <th>Date</th>
                      <th>Check-in</th>
                      <th>Check-out</th>
                      <th>Status</th>
                      <th>Working Hours</th>
                    </tr>
                  </thead>
                  <tbody>
                    {[...adminMonthRecords]
                      .sort((a, b) =>
                        String(b.attendanceDate || '').localeCompare(String(a.attendanceDate || ''))
                      )
                      .map((record, index) => (
                        <tr key={record.attendanceId ?? `${record.employeeId}-${record.attendanceDate}-${index}`}>
                          <td>{record.employeeId ?? '--'}</td>
                          <td>{formatDate(record.attendanceDate)}</td>
                          <td>{formatTime(record.checkInTime)}</td>
                          <td>{formatTime(record.checkOutTime)}</td>
                          <td>{record.status || '--'}</td>
                          <td>
                            {record.workingHours != null
                              ? `${Number(record.workingHours).toFixed(2)} hrs`
                              : '--'}
                          </td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        </main>
      </div>
    )
  }

  // Employee Dashboard
  if (user) {
    return (
      <div className="dashboard-container">
        <header className="dashboard-header">
          <h1>Attendance Management System</h1>
          <button onClick={handleLogout}>Logout</button>
        </header>

        <main className="dashboard-content">

          <section className="welcome-section">
            <h2>Welcome, {user.username}</h2>
            <p>Your Employee Dashboard</p>
          </section>

          {/* Employee Profile */}
          <section className="employee-card">
            <h3>Employee Profile</h3>

            <p>
              <strong>Name:</strong>{' '}
              {employee?.fullName || 'Loading...'}
            </p>

            <p>
              <strong>Employee ID:</strong>{' '}
              {employee?.employeeId || 'Loading...'}
            </p>

            <p>
              <strong>Employee Code:</strong>{' '}
              {employee?.employeeCode || 'Loading...'}
            </p>

            <p>
              <strong>Email:</strong>{' '}
              {employee?.email || 'Loading...'}
            </p>

            <p>
              <strong>Role:</strong> {user.role}
            </p>
          </section>

          {/* Today's Attendance */}
          <section className="employee-card">
            <h3>Today's Attendance</h3>

            <p>
              <strong>Date:</strong> {formatDate(today)}
            </p>

            <p>
              <strong>Status:</strong> {todayStatus}
            </p>

            <p>
              <strong>Check-in:</strong>{' '}
              {formatTime(todayAttendance?.checkInTime)}
            </p>

            <p>
              <strong>Check-out:</strong>{' '}
              {formatTime(todayAttendance?.checkOutTime)}
            </p>

            <button
              onClick={loadAttendance}
              disabled={historyLoading}
            >
              {historyLoading ? 'Refreshing...' : 'Refresh Attendance'}
            </button>
          </section>

          {/* Face Recognition Camera */}
          <section className="camera-card">
            <h3>Face Recognition Attendance</h3>

            <div className="camera-screen">
              {cameraOpen ? (
                <video
                  ref={videoRef}
                  autoPlay
                  playsInline
                  muted
                />
              ) : (
                <p>Camera is not started</p>
              )}
            </div>

            {!cameraOpen ? (
              <button onClick={openCamera}>
                Start Camera
              </button>
            ) : (
              <>
                <button
                  onClick={handleFaceCheckIn}
                  disabled={attendanceLoading}
                >
                  {attendanceLoading
                    ? 'Please wait...'
                    : 'Recognize & Check-in'}
                </button>

                <button
                  className="stop-button"
                  onClick={stopCamera}
                  disabled={attendanceLoading}
                >
                  Stop Camera
                </button>
              </>
            )}

            <button
              className="checkout-button"
              onClick={handleCheckOut}
              disabled={attendanceLoading}
            >
              Check-out
            </button>

            {attendanceMessage && (
              <p className="attendance-message">
                {attendanceMessage}
              </p>
            )}
          </section>

          {/* Monthly Attendance Report */}
          <section className="employee-card">
            <h3>Monthly Attendance Report</h3>

            <label>
              Select Month:{' '}
              <input
                type="month"
                value={selectedMonth}
                onChange={e => setSelectedMonth(e.target.value)}
              />
            </label>

            <div className="attendance-summary">
              <p>
                <strong>Attendance Records:</strong>{' '}
                {monthlyRecords.length}
              </p>

              <p>
                <strong>Present Days:</strong>{' '}
                {monthlyPresentDays}
              </p>

              <p>
                <strong>Total Working Hours:</strong>{' '}
                {monthlyWorkingHours.toFixed(2)} hrs
              </p>
            </div>
          </section>

          {/* Attendance History */}
          <section className="employee-card">
            <h3>Attendance History</h3>

            {historyError && (
              <p className="error-message">{historyError}</p>
            )}

            {historyLoading ? (
              <p>Loading attendance history...</p>
            ) : attendanceRecords.length === 0 ? (
              <p>No attendance records found.</p>
            ) : (
              <div className="attendance-table-wrapper">
                <table className="attendance-table">
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>Check-in</th>
                      <th>Check-out</th>
                      <th>Status</th>
                      <th>Working Hours</th>
                    </tr>
                  </thead>

                  <tbody>
                    {[...attendanceRecords]
                      .sort((a, b) =>
                        b.attendanceDate.localeCompare(a.attendanceDate)
                      )
                      .map(record => (
                        <tr key={record.attendanceId}>
                          <td>{formatDate(record.attendanceDate)}</td>
                          <td>{formatTime(record.checkInTime)}</td>
                          <td>{formatTime(record.checkOutTime)}</td>
                          <td>{record.status || '--'}</td>
                          <td>
                            {record.workingHours != null
                              ? `${Number(record.workingHours).toFixed(2)} hrs`
                              : '--'}
                          </td>
                        </tr>
                      ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>

        </main>
      </div>
    )
  }

  // Login Page
  return (
    <div className="login-container">
      <div className="login-card">
        <h1>Attendance Management System</h1>
        <h2>Login</h2>

        <form onSubmit={handleLogin}>
          <input
            type="text"
            placeholder="Enter Username"
            value={username}
            onChange={e => setUsername(e.target.value)}
            required
          />

          <input
            type="password"
            placeholder="Enter Password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            required
          />

          <button type="submit" disabled={loading}>
            {loading ? 'Logging in...' : 'Login'}
          </button>
        </form>

        {error && (
          <p className="error-message">{error}</p>
        )}
      </div>
    </div>
  )
}

export default App
