package org.vajradevam.attendance.service;

import org.vajradevam.attendance.dto.TimetableRequest;
import org.vajradevam.attendance.dto.TimetableResponse;
import org.vajradevam.attendance.entity.ClassEntity;
import org.vajradevam.attendance.entity.Timetable;
import org.vajradevam.attendance.entity.User;
import org.vajradevam.attendance.repository.ClassRepository;
import org.vajradevam.attendance.repository.TimetableRepository;
import org.vajradevam.attendance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TimetableService {

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClassRepository classRepository;

    @Transactional
    public TimetableResponse createTimetableEntry(TimetableRequest request) {
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (teacher.getRole() != User.Role.TEACHER) {
            throw new RuntimeException("User is not a teacher");
        }

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Timetable timetable = new Timetable();
        timetable.setTeacher(teacher);
        timetable.setClassEntity(classEntity);
        timetable.setDayOfWeek(request.getDayOfWeek());
        timetable.setStartTime(LocalTime.parse(request.getStartTime()));
        timetable.setEndTime(LocalTime.parse(request.getEndTime()));
        timetable.setSubject(request.getSubject());

        Timetable savedTimetable = timetableRepository.save(timetable);
        return TimetableResponse.fromTimetable(savedTimetable);
    }

    public List<TimetableResponse> getAllTimetableEntries() {
        return timetableRepository.findAll()
                .stream()
                .map(TimetableResponse::fromTimetable)
                .collect(Collectors.toList());
    }

    public List<TimetableResponse> getTimetableByTeacher(Long teacherId) {
        return timetableRepository.findByTeacherId(teacherId)
                .stream()
                .map(TimetableResponse::fromTimetable)
                .collect(Collectors.toList());
    }

    public TimetableResponse getTimetableById(Long id) {
        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Timetable entry not found"));
        return TimetableResponse.fromTimetable(timetable);
    }

    @Transactional
    public TimetableResponse updateTimetableEntry(Long id, TimetableRequest request) {
        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Timetable entry not found"));

        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (teacher.getRole() != User.Role.TEACHER) {
            throw new RuntimeException("User is not a teacher");
        }

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        timetable.setTeacher(teacher);
        timetable.setClassEntity(classEntity);
        timetable.setDayOfWeek(request.getDayOfWeek());
        timetable.setStartTime(LocalTime.parse(request.getStartTime()));
        timetable.setEndTime(LocalTime.parse(request.getEndTime()));
        timetable.setSubject(request.getSubject());

        Timetable updatedTimetable = timetableRepository.save(timetable);
        return TimetableResponse.fromTimetable(updatedTimetable);
    }

    @Transactional
    public void deleteTimetableEntry(Long id) {
        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Timetable entry not found"));
        timetableRepository.delete(timetable);
    }
}
