import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Auth APIs
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  getCurrentUser: () => api.get('/auth/me'),
  logout: () => api.post('/auth/logout'),
};

// Admin APIs
export const adminAPI = {
  // Teachers
  getTeachers: () => api.get('/admin/teachers'),
  getTeacher: (id) => api.get(`/admin/teachers/${id}`),
  createTeacher: (data) => api.post('/admin/teachers', data),
  updateTeacher: (id, data) => api.put(`/admin/teachers/${id}`, data),
  deleteTeacher: (id) => api.delete(`/admin/teachers/${id}`),

  // Students
  getStudents: (classId) => api.get('/admin/students', { params: { classId } }),
  getStudent: (id) => api.get(`/admin/students/${id}`),
  createStudent: (data) => api.post('/admin/students', data),
  updateStudent: (id, data) => api.put(`/admin/students/${id}`, data),
  deleteStudent: (id) => api.delete(`/admin/students/${id}`),

  // Classes
  getClasses: () => api.get('/admin/classes'),
  getClass: (id) => api.get(`/admin/classes/${id}`),
  createClass: (data) => api.post('/admin/classes', data),
  updateClass: (id, data) => api.put(`/admin/classes/${id}`, data),
  deleteClass: (id) => api.delete(`/admin/classes/${id}`),

  // Timetable
  getTimetable: () => api.get('/admin/timetable'),
  getTimetableEntry: (id) => api.get(`/admin/timetable/${id}`),
  getTeacherTimetable: (teacherId) => api.get(`/admin/timetable/teacher/${teacherId}`),
  createTimetableEntry: (data) => api.post('/admin/timetable', data),
  updateTimetableEntry: (id, data) => api.put(`/admin/timetable/${id}`, data),
  deleteTimetableEntry: (id) => api.delete(`/admin/timetable/${id}`),
};

// Teacher APIs
export const teacherAPI = {
  // Timetable
  getMyTimetable: () => api.get('/teacher/timetable'),
  getTodayTimetable: () => api.get('/teacher/timetable/today'),
  getMyClasses: () => api.get('/teacher/classes'),
  getClassStudents: (classId) => api.get(`/teacher/classes/${classId}/students`),

  // Attendance
  markAttendance: (data) => api.post('/teacher/attendance', data),
  markBulkAttendance: (data) => api.post('/teacher/attendance/bulk', data),
  markAllPresent: (data) => api.post('/teacher/attendance/mark-all-present', data),
  getClassAttendance: (classId, date) => api.get(`/teacher/attendance/class/${classId}`, { params: { date } }),
  updateAttendance: (id, status) => api.put(`/teacher/attendance/${id}`, { status }),

  // Statistics
  getClassStats: (classId, date) => api.get(`/teacher/stats/class/${classId}`, { params: { date } }),
  getStudentStats: (studentId) => api.get(`/teacher/stats/student/${studentId}`),
  getOverviewStats: (days) => api.get('/teacher/stats/overview', { params: { days } }),
};

export default api;
