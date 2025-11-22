import React, { useEffect, useState } from 'react';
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
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Typography,
  Alert,
  Snackbar,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
} from '@mui/material';
import {
  Add as AddIcon,
  Edit as EditIcon,
  Delete as DeleteIcon,
  People as PeopleIcon,
  School as SchoolIcon,
  Class as ClassIcon,
  Schedule as ScheduleIcon,
} from '@mui/icons-material';
import DashboardLayout from '../../components/layout/DashboardLayout';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import { adminAPI } from '../../services/api';

const menuItems = [
  { text: 'Dashboard', icon: <SchoolIcon />, path: '/admin' },
  { text: 'Teachers', icon: <PeopleIcon />, path: '/admin/teachers' },
  { text: 'Students', icon: <SchoolIcon />, path: '/admin/students' },
  { text: 'Classes', icon: <ClassIcon />, path: '/admin/classes' },
  { text: 'Timetable', icon: <ScheduleIcon />, path: '/admin/timetable' },
];

export default function StudentManagement() {
  const [students, setStudents] = useState([]);
  const [classes, setClasses] = useState([]);
  const [selectedClass, setSelectedClass] = useState('');
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    rollNumber: '',
    classId: '',
    email: '',
  });
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  useEffect(() => {
    loadClasses();
    loadStudents();
  }, []);

  useEffect(() => {
    loadStudents(selectedClass);
  }, [selectedClass]);

  const loadClasses = async () => {
    try {
      const response = await adminAPI.getClasses();
      setClasses(response.data);
    } catch (error) {
      showSnackbar('Failed to load classes', 'error');
    }
  };

  const loadStudents = async (classId = null) => {
    try {
      const response = await adminAPI.getStudents(classId || undefined);
      setStudents(response.data);
    } catch (error) {
      showSnackbar('Failed to load students', 'error');
    } finally {
      setLoading(false);
    }
  };

  const showSnackbar = (message, severity = 'success') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleAddClick = () => {
    setSelectedStudent(null);
    setFormData({ name: '', rollNumber: '', classId: selectedClass || '', email: '' });
    setDialogOpen(true);
  };

  const handleEditClick = (student) => {
    setSelectedStudent(student);
    setFormData({
      name: student.name,
      rollNumber: student.rollNumber,
      classId: student.classId,
      email: student.email || '',
    });
    setDialogOpen(true);
  };

  const handleDeleteClick = (student) => {
    setSelectedStudent(student);
    setDeleteDialogOpen(true);
  };

  const handleSave = async () => {
    try {
      if (selectedStudent) {
        await adminAPI.updateStudent(selectedStudent.id, formData);
        showSnackbar('Student updated successfully');
      } else {
        await adminAPI.createStudent(formData);
        showSnackbar('Student created successfully');
      }
      setDialogOpen(false);
      loadStudents(selectedClass);
    } catch (error) {
      showSnackbar(error.response?.data || 'Operation failed', 'error');
    }
  };

  const handleDelete = async () => {
    try {
      await adminAPI.deleteStudent(selectedStudent.id);
      showSnackbar('Student deleted successfully');
      setDeleteDialogOpen(false);
      loadStudents(selectedClass);
    } catch (error) {
      showSnackbar('Failed to delete student', 'error');
    }
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  if (loading) return <DashboardLayout menuItems={menuItems} title="Students"><LoadingSpinner /></DashboardLayout>;

  return (
    <DashboardLayout menuItems={menuItems} title="Student Management">
      <Box sx={{ mb: 3, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h4">Students</Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleAddClick}
        >
          Add Student
        </Button>
      </Box>

      <Box sx={{ mb: 3 }}>
        <FormControl sx={{ minWidth: 200 }}>
          <InputLabel>Filter by Class</InputLabel>
          <Select
            value={selectedClass}
            label="Filter by Class"
            onChange={(e) => setSelectedClass(e.target.value)}
          >
            <MenuItem value="">All Classes</MenuItem>
            {classes.map((cls) => (
              <MenuItem key={cls.id} value={cls.id}>
                {cls.name} - {cls.section}
              </MenuItem>
            ))}
          </Select>
        </FormControl>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell><strong>Roll Number</strong></TableCell>
              <TableCell><strong>Name</strong></TableCell>
              <TableCell><strong>Class</strong></TableCell>
              <TableCell><strong>Email</strong></TableCell>
              <TableCell align="right"><strong>Actions</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {students.map((student) => (
              <TableRow key={student.id} hover>
                <TableCell>{student.rollNumber}</TableCell>
                <TableCell>{student.name}</TableCell>
                <TableCell>{student.className}</TableCell>
                <TableCell>{student.email || '-'}</TableCell>
                <TableCell align="right">
                  <IconButton
                    size="small"
                    color="primary"
                    onClick={() => handleEditClick(student)}
                  >
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    size="small"
                    color="error"
                    onClick={() => handleDeleteClick(student)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
            {students.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} align="center">
                  No students found
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          {selectedStudent ? 'Edit Student' : 'Add Student'}
        </DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            name="name"
            label="Full Name"
            type="text"
            fullWidth
            required
            value={formData.name}
            onChange={handleChange}
            sx={{ mt: 2 }}
          />
          <TextField
            margin="dense"
            name="rollNumber"
            label="Roll Number"
            type="text"
            fullWidth
            required
            value={formData.rollNumber}
            onChange={handleChange}
          />
          <FormControl fullWidth margin="dense" required>
            <InputLabel>Class</InputLabel>
            <Select
              name="classId"
              value={formData.classId}
              label="Class"
              onChange={handleChange}
            >
              {classes.map((cls) => (
                <MenuItem key={cls.id} value={cls.id}>
                  {cls.name} - {cls.section}
                </MenuItem>
              ))}
            </Select>
          </FormControl>
          <TextField
            margin="dense"
            name="email"
            label="Email"
            type="email"
            fullWidth
            value={formData.email}
            onChange={handleChange}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleSave} variant="contained">
            {selectedStudent ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>

      <ConfirmDialog
        open={deleteDialogOpen}
        title="Delete Student"
        message={`Are you sure you want to delete ${selectedStudent?.name}? This will also delete all attendance records.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteDialogOpen(false)}
      />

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
