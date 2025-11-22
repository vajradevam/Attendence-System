import React, { useEffect, useState } from 'react';
import {
  Grid,
  Card,
  CardContent,
  Typography,
  Box,
  Paper,
  List,
  ListItem,
  ListItemText,
} from '@mui/material';
import {
  Event as EventIcon,
  Assignment as AssignmentIcon,
  BarChart as BarChartIcon,
} from '@mui/icons-material';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { teacherAPI } from '../../services/api';

const menuItems = [
  { text: 'Dashboard', icon: <EventIcon />, path: '/teacher' },
  { text: 'Mark Attendance', icon: <AssignmentIcon />, path: '/teacher/attendance' },
  { text: 'Statistics', icon: <BarChartIcon />, path: '/teacher/statistics' },
];

export default function TeacherDashboard() {
  const [todayClasses, setTodayClasses] = useState([]);

  useEffect(() => {
    loadTodayClasses();
  }, []);

  const loadTodayClasses = async () => {
    try {
      const response = await teacherAPI.getTodayTimetable();
      setTodayClasses(response.data);
    } catch (error) {
      console.error('Failed to load today classes:', error);
    }
  };

  return (
    <DashboardLayout menuItems={menuItems} title="Teacher Dashboard">
      <Typography variant="h4" sx={{ mb: 4 }}>
        Welcome, Teacher!
      </Typography>

      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Today's Classes
              </Typography>
              {todayClasses.length > 0 ? (
                <List>
                  {todayClasses.map((cls, index) => (
                    <ListItem key={index}>
                      <ListItemText
                        primary={`${cls.className} - ${cls.subject}`}
                        secondary={`${cls.startTime} - ${cls.endTime}`}
                      />
                    </ListItem>
                  ))}
                </List>
              ) : (
                <Typography variant="body2" color="text.secondary">
                  No classes scheduled for today
                </Typography>
              )}
            </CardContent>
          </Card>
        </Grid>

        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Quick Actions
              </Typography>
              <Typography variant="body2">
                Use the sidebar to mark attendance or view statistics
              </Typography>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </DashboardLayout>
  );
}
