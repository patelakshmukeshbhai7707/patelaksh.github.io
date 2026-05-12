// Global state
let currentUser = null;
let isClockedIn = false;
let locationHistory = [];
let employeesData = [
    { id: 1, name: 'John Doe', status: 'Present', hours: '8.2h', location: 'Office' },
    { id: 2, name: 'Jane Smith', status: 'Present', hours: '7.8h', location: 'Warehouse' },
    { id: 3, name: 'Mike Johnson', status: 'Absent', hours: '0h', location: 'N/A' },
    // Add more sample data
];

// Initialize video for face scanning
async function initVideo() {
    const video = document.getElementById('video');
    const stream = await navigator.mediaDevices.getUserMedia({ 
        video: { width: 640, height: 480 } 
    });
    video.srcObject = stream;
}

// Face recognition simulation (replace with actual face-api.js)
async function scanFace() {
    const canvas = document.getElementById('canvas');
    const video = document.getElementById('video');
    const ctx = canvas.getContext('2d');
    
    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;
    ctx.drawImage(video, 0, 0);
    
    // Simulate face detection
    document.getElementById('status').textContent = 'Face recognized! Logging in...';
    setTimeout(() => {
        // Simulate successful login
        currentUser = { id: 1, name: 'John Doe', role: 'employee' };
        window.location.href = 'dashboard-employee.html';
    }, 1500);
}

// Dashboard initialization
function initEmployeeDashboard() {
    updateTime();
    loadAttendanceData();
    setupEventListeners();
    
    // Check clock-in status
    const todayStatus = localStorage.getItem('clockedInToday');
    if (todayStatus === 'true') {
        isClockedIn = true;
        document.getElementById('todayStatus').textContent = 'Clocked In';
        document.getElementById('todayStatus').className = 'status-active';
        document.getElementById('clockInBtn').disabled = true;
        document.getElementById('clockOutBtn').disabled = false;
    }
}

function initOwnerDashboard() {
    loadEmployeesData();
    updateLiveTracking();
    loadReports();
}

function setupEventListeners() {
    // Clock in/out
    document.getElementById('clockInBtn')?.addEventListener('click', clockIn);
    document.getElementById('clockOutBtn')?.addEventListener('click', clockOut);
    document.getElementById('logoutBtn')?.addEventListener('click', logout);
    
    // Login handlers
    document.getElementById('employeeBtn')?.addEventListener('click', () => switchRole('employee'));
    document.getElementById('ownerBtn')?.addEventListener('click', () => switchRole('owner'));
    document.getElementById('scanBtn')?.addEventListener('click', scanFace);
    document.getElementById('ownerLoginBtn')?.addEventListener('click', ownerLogin);
}

function clockIn() {
    isClockedIn = true;
    const now = new Date();
    localStorage.setItem('clockedInToday', 'true');
    localStorage.setItem('clockInTime', now.toISOString());
    
    document.getElementById('todayStatus').textContent = `Clocked In at ${now.toLocaleTimeString()}`;
    document.getElementById('clockInBtn').disabled = true;
    document.getElementById('clockOutBtn').disabled = false;
    
    addAttendanceLog('Clock In', now);
    startLocationTracking();
}

function clockOut() {
    isClockedIn = false;
    const now = new Date();
    const clockInTime = new Date(localStorage.getItem('clockInTime'));
    const hours = ((now - clockInTime) / (1000 * 60 * 60)).toFixed(1);
    
    localStorage.removeItem('clockedInToday');
    
    document.getElementById('todayStatus').textContent = `Clocked Out - ${hours}h worked`;
    document.getElementById('clockInBtn').disabled = false;
    document.getElementById('clockOutBtn').disabled = true;
    
    addAttendanceLog('Clock Out', now, hours);
    stopLocationTracking();
}

function startLocationTracking() {
    if (navigator.geolocation) {
        const watchId = navigator.geolocation.watchPosition(
            (position) => {
                const location = {
                    lat: position.coords.latitude,
                    lng: position.coords.longitude,
                    timestamp: new Date(),
                    place: getLocationName(position.coords.latitude, position.coords.longitude)
                };
                locationHistory.push(location);
                updateLocationDisplay();
            },
            null,
            { enableHighAccuracy: true, timeout: 5000, maximumAge: 60000 }
        );
    }
}

function updateLocationDisplay() {
    const container = document.getElementById('locationHistory');
    if (!container) return;
    
    container.innerHTML = locationHistory.slice(-5).map(loc => `
        <div class="location-item">
            <span>${loc.place}</span>
            <span>${loc.timestamp.toLocaleTimeString()}</span>
        </div>
    `).join('');
}

function addAttendanceLog(action, time, hours = null) {
    const container = document.getElementById('attendanceLog');
    if (!container) return;
    
    const logItem = document.createElement('div');
    logItem.className = 'log-item';
    logItem.innerHTML = `
        <div>
            <strong>${action}</strong> - ${time.toLocaleString()}
            ${hours ? `<br><small>${hours} hours worked</small>` : ''}
        </div>
    `;
    container.insertBefore(logItem, container.firstChild);
}

function loadAttendanceData() {
    // Load from localStorage or simulate
    const logs = JSON.parse(localStorage.getItem('attendanceLogs') || '[]');
    logs.forEach(log => addAttendanceLog(log.action, new Date(log.time), log.hours));
}

function loadEmployeesData() {
    const container = document.getElementById('employeesList');
    if (!container) return;
    
    container.innerHTML = employeesData.map(emp => `
        <div class="employee-card" data-id="${emp.id}">
            <div class="employee-info">
                <h4>${emp.name}</h4>
                <div class="status ${emp.status.toLowerCase()}">${emp.status}</div>
                <div>${emp.hours} | ${emp.location}</div>
            </div>
        </div>
    `).join('');
}

function updateLiveTracking() {
    const container = document.getElementById('liveEmployees');
    if (!container) return;
    
    const liveEmployees = employeesData.filter(emp => emp.status === 'Present');
    container.innerHTML = liveEmployees.map(emp => `
        <div class="live-employee">
            <strong>${emp.name}</strong> - ${emp.location}
        </div>
    `).join('');
}

function loadReports() {
    const container = document.getElementById('reportsTable');
    if (!container) return;
    
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>Employee</th>
                    <th>Status</th>
                    <th>Hours</th>
                    <th>Location</th>
                    <th>Last Seen</th>
                </tr>
            </thead>
            <tbody>
                ${employeesData.map(emp => `
                    <tr>
                        <td>${emp.name}</td>
                        <td><span class="status ${emp.status.toLowerCase()}">${emp.status}</span></td>
                        <td>${emp.hours}</td>
                        <td>${emp.location}</td>
                        <td>${new Date().toLocaleTimeString()}</td>
                    </tr>
                `).join('')}
            </tbody>
        </table>
    `;
}

function updateTime() {
    const now = new Date();
    document.getElementById('currentTime') && (document.getElementById('currentTime').textContent = now.toLocaleTimeString());
    setTimeout(updateTime, 1000);
}

function switchRole(role) {
    document.querySelectorAll('.role-btn').forEach(btn => btn.classList.remove('active'));
    event.target.classList.add('active');
    
    document.querySelectorAll('.login-form').forEach(form => form.classList.remove('active'));
    document.getElementById(role + 'Login').classList.add('active');
}

function ownerLogin() {
    const pin = document.getElementById('ownerPin').value;
    if (pin === '1234') { // Demo PIN
        window.location.href = 'dashboard-owner.html';
    } else {
        alert('Invalid PIN');
    }
}

function logout() {
    localStorage.clear();
    window.location.href = 'index.html';
}

function getLocationName(lat, lng) {
    // Simulate location names based on coordinates
    const locations = {
        'office': { lat: 40.7128, lng: -74.0060 },
        'warehouse': { lat: 40.7589, lng: -73.9851 },
        'meeting': { lat: 40.7505, lng: -73.9934 }
    };
    
    // Simple distance calculation for demo
    return Math.random() > 0.5 ? 'Office' : 'Warehouse';
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    initVideo();
    setupEventListeners();
    updateTime();
});