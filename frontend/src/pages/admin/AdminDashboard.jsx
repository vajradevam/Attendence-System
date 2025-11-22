import React, { useEffect, useState } from 'react';
import {
  Grid,
  Card,
  CardContent,
  Typography,
  Box,
} from '@mui/material';
import {
  People as PeopleIcon,
  School as SchoolIcon,
  Class as ClassIcon,
  Schedule as ScheduleIcon,
} from '@mui/icons-material';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { adminAPI } from '../../services/api';

const menuItems = [
  { text: 'Dashboard', icon: <SchoolIcon />, path: '/admin' },
  { text: 'Teachers', icon: <PeopleIcon />, path: '/admin/teachers' },
  { text: 'Students', icon: <SchoolIcon />, path: '/admin/students' },
  { text: 'Classes', icon: <ClassIcon />, path: '/admin/classes' },
  { text: 'Timetable', icon: <ScheduleIcon />, path: '/admin/timetable' },
];

function StatCard({ title, value, icon, color }) {
  return (
    <Card>
      <CardContent>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Box>
            <Typography color="textSecondary" gutterBottom variant="overline">
              {title}
            </Typography>
            <Typography variant="h3">{value}</Typography>
          </Box>
          <Box
            sx={{
              backgroundColor: color,
              borderRadius: '50%',
              width: 56,
              height: 56,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              color: 'white',
            }}
          >
            {icon}
          </Box>
        </Box>
      </CardContent>
    </Card>
  );
}

export default function AdminDashboard() {
  const [stats, setStats] = useState({
    teachers: 0,
    students: 0,
    classes: 0,
    timetable: 0,
  });

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    try {
      const [teachers, students, classes, timetable] = await Promise.all([
        adminAPI.getTeachers(),
        adminAPI.getStudents(),
        adminAPI.getClasses(),
        adminAPI.getTimetable(),
      ]);

      setStats({
        teachers: teachers.data.length,
        students: students.data.length,
        classes: classes.data.length,
        timetable: timetable.data.length,
      });
    } catch (error) {
      console.error('Failed to load stats:', error);
    }
  };

  return (
    <DashboardLayout menuItems={menuItems} title="Dashboard">
      <Typography variant="h4" sx={{ mb: 4 }}>
        Welcome to Admin Dashboard
      </Typography>

      <Grid container spacing={3}>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Total Teachers"
            value={stats.teachers}
            icon={<PeopleIcon />}
            color="#1976d2"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Total Students"
            value={stats.students}
            icon={<SchoolIcon />}
            color="#2e7d32"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Total Classes"
            value={stats.classes}
            icon={<ClassIcon />}
            color="#ed6c02"
          />
        </Grid>
        <Grid item xs={12} sm={6} md={3}>
          <StatCard
            title="Timetable Entries"
            value={stats.timetable}
            icon={<ScheduleIcon />}
            color="#9c27b0"
          />
        </Grid>
      </Grid>

      <Card sx={{ mt: 4 }}>
        <CardContent>
          <Typography variant="h6" gutterBottom>
            Quick Actions
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Use the sidebar to navigate to different sections of the admin panel.
          </Typography>
        </CardContent>
      </Card>
    </DashboardLayout>
  );
}
