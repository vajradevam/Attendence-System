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
  Chip,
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

export default function ClassManagement() {
  const [classes, setClasses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [selectedClass, setSelectedClass] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    semester: '',
    section: '',
  });
  const [snackbar, setSnackbar] = useState({ open: false, message: '', severity: 'success' });

  useEffect(() => {
    loadClasses();
  }, []);

  const loadClasses = async () => {
    try {
      const response = await adminAPI.getClasses();
      setClasses(response.data);
    } catch (error) {
      showSnackbar('Failed to load classes', 'error');
    } finally {
      setLoading(false);
    }
  };

  const showSnackbar = (message, severity = 'success') => {
    setSnackbar({ open: true, message, severity });
  };

  const handleAddClick = () => {
    setSelectedClass(null);
    setFormData({ name: '', semester: '', section: '' });
    setDialogOpen(true);
  };

  const handleEditClick = (cls) => {
    setSelectedClass(cls);
    setFormData({
      name: cls.name,
      semester: cls.semester || '',
      section: cls.section || '',
    });
    setDialogOpen(true);
  };

  const handleDeleteClick = (cls) => {
    setSelectedClass(cls);
    setDeleteDialogOpen(true);
  };

  const handleSave = async () => {
    try {
      if (selectedClass) {
        await adminAPI.updateClass(selectedClass.id, formData);
        showSnackbar('Class updated successfully');
      } else {
        await adminAPI.createClass(formData);
        showSnackbar('Class created successfully');
      }
      setDialogOpen(false);
      loadClasses();
    } catch (error) {
      showSnackbar(error.response?.data || 'Operation failed', 'error');
    }
  };

  const handleDelete = async () => {
    try {
      await adminAPI.deleteClass(selectedClass.id);
      showSnackbar('Class deleted successfully');
      setDeleteDialogOpen(false);
      loadClasses();
    } catch (error) {
      showSnackbar('Failed to delete class', 'error');
    }
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  if (loading) return <DashboardLayout menuItems={menuItems} title="Classes"><LoadingSpinner /></DashboardLayout>;

  return (
    <DashboardLayout menuItems={menuItems} title="Class Management">
      <Box sx={{ mb: 3, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <Typography variant="h4">Classes</Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleAddClick}
        >
          Add Class
        </Button>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell><strong>Class Name</strong></TableCell>
              <TableCell><strong>Semester</strong></TableCell>
              <TableCell><strong>Section</strong></TableCell>
              <TableCell><strong>Students</strong></TableCell>
              <TableCell align="right"><strong>Actions</strong></TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {classes.map((cls) => (
              <TableRow key={cls.id} hover>
                <TableCell>{cls.name}</TableCell>
                <TableCell>{cls.semester || '-'}</TableCell>
                <TableCell>{cls.section || '-'}</TableCell>
                <TableCell>
                  <Chip label={cls.studentCount || 0} color="primary" size="small" />
                </TableCell>
                <TableCell align="right">
                  <IconButton
                    size="small"
                    color="primary"
                    onClick={() => handleEditClick(cls)}
                  >
                    <EditIcon />
                  </IconButton>
                  <IconButton
                    size="small"
                    color="error"
                    onClick={() => handleDeleteClick(cls)}
                  >
                    <DeleteIcon />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
            {classes.length === 0 && (
              <TableRow>
                <TableCell colSpan={5} align="center">
                  No classes found
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle>
          {selectedClass ? 'Edit Class' : 'Add Class'}
        </DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            margin="dense"
            name="name"
            label="Class Name"
            type="text"
            fullWidth
            required
            value={formData.name}
            onChange={handleChange}
            sx={{ mt: 2 }}
          />
          <TextField
            margin="dense"
            name="semester"
            label="Semester"
            type="text"
            fullWidth
            value={formData.semester}
            onChange={handleChange}
          />
          <TextField
            margin="dense"
            name="section"
            label="Section"
            type="text"
            fullWidth
            value={formData.section}
            onChange={handleChange}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleSave} variant="contained">
            {selectedClass ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>

      <ConfirmDialog
        open={deleteDialogOpen}
        title="Delete Class"
        message={`Are you sure you want to delete ${selectedClass?.name}? This will delete all students, timetable entries, and attendance records for this class.`}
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
