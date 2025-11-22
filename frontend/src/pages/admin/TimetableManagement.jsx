import React, { useState, useEffect } from 'react';
import {
  Typography, Box, Paper, Button, Table, TableBody, TableCell, TableContainer,
  TableHead, TableRow, IconButton, Dialog, DialogTitle, DialogContent,
  DialogActions, TextField, MenuItem, Alert, Chip, FormControl, InputLabel, Select
} from '@mui/material';
import {
  People as PeopleIcon,
  School as SchoolIcon,
  Class as ClassIcon,
  Schedule as ScheduleIcon,
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
} from '@mui/icons-material';
import DashboardLayout from '../../components/layout/DashboardLayout';
import api from '../../services/api';

const menuItems = [
  { text: 'Dashboard', icon: <SchoolIcon />, path: '/admin' },
  { text: 'Teachers', icon: <PeopleIcon />, path: '/admin/teachers' },
  { text: 'Students', icon: <SchoolIcon />, path: '/admin/students' },
  { text: 'Classes', icon: <ClassIcon />, path: '/admin/classes' },
  { text: 'Timetable', icon: <ScheduleIcon />, path: '/admin/timetable' },
];

const DAYS_OF_WEEK = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];

export default function TimetableManagement() {
  const [timetable, setTimetable] = useState([]);
  const [teachers, setTeachers] = useState([]);
  const [classes, setClasses] = useState([]);
  const [openDialog, setOpenDialog] = useState(false);
  const [editingEntry, setEditingEntry] = useState(null);
  const [filterTeacher, setFilterTeacher] = useState('');
  const [filterClass, setFilterClass] = useState('');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [formData, setFormData] = useState({
    teacherId: '',
    classId: '',
    dayOfWeek: 'MONDAY',
    startTime: '',
    endTime: '',
    subject: ''
  });

  useEffect(() => {
    fetchTimetable();
    fetchTeachers();
    fetchClasses();
  }, []);

  const fetchTimetable = async () => {
    try {
      const response = await api.get('/admin/timetable');
      setTimetable(response.data);
    } catch (err) {
      setError('Failed to fetch timetable');
    }
  };

  const fetchTeachers = async () => {
    try {
      const response = await api.get('/admin/teachers');
      setTeachers(response.data);
    } catch (err) {
      console.error('Failed to fetch teachers', err);
    }
  };

  const fetchClasses = async () => {
    try {
      const response = await api.get('/admin/classes');
      setClasses(response.data);
    } catch (err) {
      console.error('Failed to fetch classes', err);
    }
  };

  const handleOpenDialog = (entry = null) => {
    if (entry) {
      setEditingEntry(entry);
      setFormData({
        teacherId: entry.teacherId,
        classId: entry.classId,
        dayOfWeek: entry.dayOfWeek,
        startTime: entry.startTime,
        endTime: entry.endTime,
        subject: entry.subject
      });
    } else {
      setEditingEntry(null);
      setFormData({
        teacherId: '',
        classId: '',
        dayOfWeek: 'MONDAY',
        startTime: '',
        endTime: '',
        subject: ''
      });
    }
    setOpenDialog(true);
  };

  const handleCloseDialog = () => {
    setOpenDialog(false);
    setEditingEntry(null);
    setError('');
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async () => {
    try {
      if (editingEntry) {
        await api.put(`/admin/timetable/${editingEntry.id}`, formData);
        setSuccess('Timetable entry updated successfully');
      } else {
        await api.post('/admin/timetable', formData);
        setSuccess('Timetable entry created successfully');
      }
      handleCloseDialog();
      fetchTimetable();
      setTimeout(() => setSuccess(''), 3000);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save timetable entry');
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this timetable entry?')) {
      try {
        await api.delete(`/admin/timetable/${id}`);
        setSuccess('Timetable entry deleted successfully');
        fetchTimetable();
        setTimeout(() => setSuccess(''), 3000);
      } catch (err) {
        setError('Failed to delete timetable entry');
      }
    }
  };

  const filteredTimetable = timetable.filter(entry => {
    if (filterTeacher && entry.teacherId !== parseInt(filterTeacher)) return false;
    if (filterClass && entry.classId !== parseInt(filterClass)) return false;
    return true;
  });

  const getDayColor = (day) => {
    const colors = {
      MONDAY: 'primary',
      TUESDAY: 'secondary',
      WEDNESDAY: 'success',
      THURSDAY: 'warning',
      FRIDAY: 'info',
      SATURDAY: 'error',
      SUNDAY: 'default'
    };
    return colors[day] || 'default';
  };

  return (
    <DashboardLayout menuItems={menuItems} title="Timetable Management">
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h4">Timetable Management</Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={() => handleOpenDialog()}
        >
          Add Entry
        </Button>
      </Box>

      {error && <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError('')}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 2 }} onClose={() => setSuccess('')}>{success}</Alert>}

      <Paper sx={{ p: 2, mb: 3 }}>
        <Box sx={{ display: 'flex', gap: 2 }}>
          <FormControl sx={{ minWidth: 200 }}>
            <InputLabel>Filter by Teacher</InputLabel>
            <Select
              value={filterTeacher}
              label="Filter by Teacher"
              onChange={(e) => setFilterTeacher(e.target.value)}
            >
              <MenuItem value="">All Teachers</MenuItem>
              {teachers.map(teacher => (
                <MenuItem key={teacher.id} value={teacher.id}>{teacher.fullName}</MenuItem>
              ))}
            </Select>
          </FormControl>
          <FormControl sx={{ minWidth: 200 }}>
            <InputLabel>Filter by Class</InputLabel>
            <Select
              value={filterClass}
              label="Filter by Class"
              onChange={(e) => setFilterClass(e.target.value)}
            >
              <MenuItem value="">All Classes</MenuItem>
              {classes.map(cls => (
                <MenuItem key={cls.id} value={cls.id}>{cls.name}</MenuItem>
              ))}
            </Select>
          </FormControl>
        </Box>
      </Paper>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Day</TableCell>
              <TableCell>Time</TableCell>
              <TableCell>Teacher</TableCell>
              <TableCell>Class</TableCell>
              <TableCell>Subject</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {filteredTimetable.length === 0 ? (
              <TableRow>
                <TableCell colSpan={6} align="center">No timetable entries found</TableCell>
              </TableRow>
            ) : (
              filteredTimetable.map((entry) => (
                <TableRow key={entry.id}>
                  <TableCell>
                    <Chip label={entry.dayOfWeek} color={getDayColor(entry.dayOfWeek)} size="small" />
                  </TableCell>
                  <TableCell>{entry.startTime} - {entry.endTime}</TableCell>
                  <TableCell>{entry.teacherName}</TableCell>
                  <TableCell>{entry.className}</TableCell>
                  <TableCell>{entry.subject}</TableCell>
                  <TableCell align="right">
                    <IconButton onClick={() => handleOpenDialog(entry)} color="primary">
                      <EditIcon />
                    </IconButton>
                    <IconButton onClick={() => handleDelete(entry.id)} color="error">
                      <DeleteIcon />
                    </IconButton>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={openDialog} onClose={handleCloseDialog} maxWidth="sm" fullWidth>
        <DialogTitle>{editingEntry ? 'Edit Timetable Entry' : 'Add Timetable Entry'}</DialogTitle>
        <DialogContent>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, mt: 1 }}>
            <TextField
              select
              label="Teacher"
              name="teacherId"
              value={formData.teacherId}
              onChange={handleInputChange}
              fullWidth
              required
            >
              {teachers.map(teacher => (
                <MenuItem key={teacher.id} value={teacher.id}>{teacher.fullName}</MenuItem>
              ))}
            </TextField>

            <TextField
              select
              label="Class"
              name="classId"
              value={formData.classId}
              onChange={handleInputChange}
              fullWidth
              required
            >
              {classes.map(cls => (
                <MenuItem key={cls.id} value={cls.id}>{cls.name}</MenuItem>
              ))}
            </TextField>

            <TextField
              select
              label="Day of Week"
              name="dayOfWeek"
              value={formData.dayOfWeek}
              onChange={handleInputChange}
              fullWidth
              required
            >
              {DAYS_OF_WEEK.map(day => (
                <MenuItem key={day} value={day}>{day}</MenuItem>
              ))}
            </TextField>

            <TextField
              label="Start Time"
              name="startTime"
              type="time"
              value={formData.startTime}
              onChange={handleInputChange}
              fullWidth
              required
              InputLabelProps={{ shrink: true }}
            />

            <TextField
              label="End Time"
              name="endTime"
              type="time"
              value={formData.endTime}
              onChange={handleInputChange}
              fullWidth
              required
              InputLabelProps={{ shrink: true }}
            />

            <TextField
              label="Subject"
              name="subject"
              value={formData.subject}
              onChange={handleInputChange}
              fullWidth
              required
            />
          </Box>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseDialog}>Cancel</Button>
          <Button onClick={handleSubmit} variant="contained">
            {editingEntry ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>
    </DashboardLayout>
  );
}
