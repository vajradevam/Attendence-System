import React, { useEffect, useState, useCallback } from 'react';
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Chip,
  Switch,
  Snackbar,
  Alert,
  TextField,
} from '@mui/material';
import {
  Save as SaveIcon,
  CheckCircle as CheckIcon,
  Event as EventIcon,
  Assignment as AssignmentIcon,
  BarChart as BarChartIcon,
} from '@mui/icons-material';
import DashboardLayout from '../../components/layout/DashboardLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { teacherAPI } from '../../services/api';

const menuItems = [
  { text: 'Dashboard', icon: <EventIcon />, path: '/teacher' },
  { text: 'Mark Attendance', icon: <AssignmentIcon />, path: '/teacher/attendance' },
  { text: 'Statistics', icon: <BarChartIcon />, path: '/teacher/statistics' },
];

export default function AttendanceMarking() {
  const [classes, setClasses] = useState([]);
  const [students, setStudents] = useState([]);
  const [selectedClass, setSelectedClass] = useState('');
  const [date, setDate] = useState(new Date().toISOString().split('T')[0]);
  const [attendance, setAttendance] = useState({});
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });
  const [autoSaveTimer, setAutoSaveTimer] = useState(null);

  useEffect(() => {
    loadClasses();
  }, []);

  useEffect(() => {
    if (selectedClass) {
      loadStudents();
    }
  }, [selectedClass, date]);

  const loadClasses = async () => {
    try {
      const response = await teacherAPI.getMyClasses();
      setClasses(response.data);
    } catch (error) {
      showSnackbar('Failed to load classes', 'error');
    }
  };

  const loadStudents = async () => {
    setLoading(true);
    try {
      const [studentsResponse, attendanceResponse] = await Promise.all([
        teacherAPI.getClassStudents(selectedClass),
        teacherAPI.getClassAttendance(selectedClass, date)
      ]);

      setStudents(studentsResponse.data);

      const attendanceMap = {};
      attendanceResponse.data.forEach(record => {
        attendanceMap[record.studentId] = record.status;
      });

      studentsResponse.data.forEach(student => {
        if (!attendanceMap[student.id]) {
          attendanceMap[student.id] = 'ABSENT';
        }
      });

      setAttendance(attendanceMap);
    } catch (error) {
      showSnackbar('Failed to load students', 'error');
    } finally {
      setLoading(false);
    }
  };

  const showSnackbar = (message, severity = 'success') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleAttendanceChange = useCallback((studentId, status) => {
    setAttendance(prev => ({ ...prev, [studentId]: status }));

    if (autoSaveTimer) {
      clearTimeout(autoSaveTimer);
    }

    const timer = setTimeout(() => {
      autoSave(studentId, status);
    }, 500);

    setAutoSaveTimer(timer);
  }, [autoSaveTimer]);

  const autoSave = async (studentId, status) => {
    try {
      await teacherAPI.markAttendance({
        studentId,
        classId: parseInt(selectedClass),
        date,
        status,
      });
    } catch (error) {
      console.error('Auto-save failed:', error);
    }
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      const attendances = Object.entries(attendance).map(([studentId, status]) => ({
        studentId: parseInt(studentId),
        status,
      }));

      await teacherAPI.markBulkAttendance({
        classId: parseInt(selectedClass),
        date,
        attendances,
      });

      showSnackbar('Attendance saved successfully');
    } catch (error) {
      showSnackbar('Failed to save attendance', 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleMarkAllPresent = async () => {
    try {
      await teacherAPI.markAllPresent({
        classId: parseInt(selectedClass),
        date,
      });

      const newAttendance = {};
      students.forEach(student => {
        newAttendance[student.id] = 'PRESENT';
      });
      setAttendance(newAttendance);

      showSnackbar('All students marked present');
    } catch (error) {
      showSnackbar('Failed to mark all present', 'error');
    }
  };

  return (
    <DashboardLayout menuItems={menuItems} title="Mark Attendance">
      <Typography variant="h4" sx={{ mb: 3 }}>Mark Attendance</Typography>

      <Paper sx={{ p: 3, mb: 3 }}>
        <Box sx={{ display: 'flex', gap: 2, flexWrap: 'wrap', alignItems: 'center' }}>
          <FormControl sx={{ minWidth: 200 }}>
            <InputLabel>Select Class</InputLabel>
            <Select
              value={selectedClass}
              label="Select Class"
              onChange={(e) => setSelectedClass(e.target.value)}
            >
              {classes.map((cls) => (
                <MenuItem key={cls.id} value={cls.id}>
                  {cls.name}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField
            type="date"
            label="Date"
            value={date}
            onChange={(e) => setDate(e.target.value)}
            InputLabelProps={{ shrink: true }}
          />

          <Button
            variant="outlined"
            startIcon={<CheckIcon />}
            onClick={handleMarkAllPresent}
            disabled={!selectedClass || loading}
          >
            Mark All Present
          </Button>

          <Button
            variant="contained"
            startIcon={<SaveIcon />}
            onClick={handleSave}
            disabled={!selectedClass || loading || saving}
          >
            {saving ? 'Saving...' : 'Save'}
          </Button>

          <Chip label="Auto-save enabled" color="success" size="small" />
        </Box>
      </Paper>

      {loading ? (
        <LoadingSpinner />
      ) : selectedClass && students.length > 0 ? (
        <TableContainer component={Paper}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell><strong>Roll Number</strong></TableCell>
                <TableCell><strong>Name</strong></TableCell>
                <TableCell align="center"><strong>Status</strong></TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {students.map((student) => (
                <TableRow key={student.id} hover>
                  <TableCell>{student.rollNumber}</TableCell>
                  <TableCell>{student.name}</TableCell>
                  <TableCell align="center">
                    <Switch
                      checked={attendance[student.id] === 'PRESENT'}
                      onChange={(e) => handleAttendanceChange(
                        student.id,
                        e.target.checked ? 'PRESENT' : 'ABSENT'
                      )}
                      color="success"
                    />
                    <Chip
                      label={attendance[student.id] || 'ABSENT'}
                      color={attendance[student.id] === 'PRESENT' ? 'success' : 'error'}
                      size="small"
                      sx={{ ml: 1 }}
                    />
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      ) : (
        <Paper sx={{ p: 3, textAlign: 'center' }}>
          <Typography variant="body1" color="text.secondary">
            {selectedClass ? 'No students found in this class' : 'Please select a class to begin'}
          </Typography>
        </Paper>
      )}

      <Snackbar
        open={snackbar.open}
        autoHideDuration={6000}
        onClose={() => setSnackbar({ ...snackbar, open: false })}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
      >
        <Alert severity={snackbar.severity} sx={{ width: '100%' }}>
          {snackbar.message}
        </Alert>
      </Snackbar>
    </DashboardLayout>
  );
}
