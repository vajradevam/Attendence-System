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

export default function TeacherManagement() {
  const [teachers, setTeachers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [selectedTeacher, setSelectedTeacher] = useState(null);
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    fullName: '',
    email: '',
  });
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  useEffect(() => {
    loadTeachers();
  }, []);

  const loadTeachers = async () => {
    try {
      const response = await adminAPI.getTeachers();
      setTeachers(response.data);
    } catch (error) {
      showSnackbar('Failed to load teachers', 'error');
    } finally {
      setLoading(false);
    }
  };

  const showSnackbar = (message, severity = 'success') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleAddClick = () => {
    setSelectedTeacher(null);
    setFormData({ username: '', password: '', fullName: '', email: '' });
    setDialogOpen(true);
  };

  const handleEditClick = (teacher) => {
    setSelectedTeacher(teacher);
    setFormData({
      username: teacher.username,
      password: '',
      fullName: teacher.fullName,
      email: teacher.email || '',
    });
    setDialogOpen(true);
  };

  const handleDeleteClick = (teacher) => {
    setSelectedTeacher(teacher);
    setDeleteDialogOpen(true);
  };

  const handleSave = async () => {
    try {
      if (selectedTeacher) {
        await adminAPI.updateTeacher(selectedTeacher.id, formData);
        showSnackbar('Teacher updated successfully');
      } else {
        await adminAPI.createTeacher(formData);
        showSnackbar('Teacher created successfully');
      }
      setDialogOpen(false);
      loadTeachers();
    } catch (error) {
      showSnackbar(error.response?.data || 'Operation failed', 'error');
    }
  };

  const handleDelete = async () => {
    try {
      await adminAPI.deleteTeacher(selectedTeacher.id);
      showSnackbar('Teacher deleted successfully');
      setDeleteDialogOpen(false);
      loadTeachers();
    } catch (error) {
      showSnackbar('Failed to delete teacher', 'error');
    }
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  if (loading) return <DashboardLayout menuItems={menuItems} title="Teachers"><LoadingSpinner /></DashboardLayout>;

  return (
    <DashboardLayout menuItems={menuItems} title="Teacher Management">
      <Box sx={{ mb: 3, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h4">Teachers</Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleAddClick}
        >
          Add Teacher
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell><strong>Username</strong></TableCell>
              <TableCell><strong>Full Name</strong></TableCell>
              <TableCell><strong>Email</strong></TableCell>
              <TableCell align="right"><strong>Actions</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {teachers.map((teacher) => (
              <TableRow key={teacher.id} hover>
                <TableCell>{teacher.username}</TableCell>
                <TableCell>{teacher.fullName}</TableCell>
                <TableCell>{teacher.email || '-'}</TableCell>
                <TableCell align="right">
                  <IconButton
                    size="small"
                    color="primary"
                    onClick={() => handleEditClick(teacher)}
                  >
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    size="small"
                    color="error"
                    onClick={() => handleDeleteClick(teacher)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
            {teachers.length === 0 && (
              <TableRow>
                <TableCell colSpan={4} align="center">
                  No teachers found
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          {selectedTeacher ? 'Edit Teacher' : 'Add Teacher'}
        </DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            name="username"
            label="Username"
            type="text"
            fullWidth
            required
            value={formData.username}
            onChange={handleChange}
            sx={{ mt: 2 }}
          />
          <TextField
            margin="dense"
            name="password"
            label={selectedTeacher ? 'Password (leave blank to keep current)' : 'Password'}
            type="password"
            fullWidth
            required={!selectedTeacher}
            value={formData.password}
            onChange={handleChange}
          />
          <TextField
            margin="dense"
            name="fullName"
            label="Full Name"
            type="text"
            fullWidth
            required
            value={formData.fullName}
            onChange={handleChange}
          />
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
            {selectedTeacher ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>

      <ConfirmDialog
        open={deleteDialogOpen}
        title="Delete Teacher"
        message={`Are you sure you want to delete ${selectedTeacher?.fullName}? This will also delete all associated timetable entries.`}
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
