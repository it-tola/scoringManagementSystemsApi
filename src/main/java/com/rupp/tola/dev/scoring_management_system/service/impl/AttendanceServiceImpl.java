package com.rupp.tola.dev.scoring_management_system.service.impl;

import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceAdminApproveResponse;
import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceStaffResponse;
import com.rupp.tola.dev.scoring_management_system.mapper.AttendanceAdminApproveMapper;
import com.rupp.tola.dev.scoring_management_system.notification.Notification;
import com.rupp.tola.dev.scoring_management_system.entity.Attendance;
import com.rupp.tola.dev.scoring_management_system.entity.AttendanceRequest;
import com.rupp.tola.dev.scoring_management_system.entity.User;
import com.rupp.tola.dev.scoring_management_system.exception.ResourceNotFoundException;
import com.rupp.tola.dev.scoring_management_system.notification.NotificationService;
import com.rupp.tola.dev.scoring_management_system.repository.AttendanceRepository;
import com.rupp.tola.dev.scoring_management_system.repository.AttendanceStaffRequestRepository;
import com.rupp.tola.dev.scoring_management_system.repository.UserRepository;
import com.rupp.tola.dev.scoring_management_system.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static com.rupp.tola.dev.scoring_management_system.notification.NotificationStatus.PENDING;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final AttendanceStaffRequestRepository attendanceStaffRequestRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationService notificationService;
    private final AttendanceAdminApproveMapper attendanceStaffResponse;
    @Override
    public Attendance create(Attendance request) {

        LocalDate workDate = request.getStartDate().toLocalDate();

        LocalDateTime workStartTime = LocalDateTime.of(workDate, LocalTime.of(8, 0));

        User user = userRepository.findById(request.getUser().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Attendance attendance = attendanceRepository
                .findByUserIdAndWorkDate(user.getId(), workDate)
                .orElseGet(() -> {
                    Attendance newAttendance = new Attendance();
                    newAttendance.setUser(user);
                    newAttendance.setWorkDate(workDate);
                    newAttendance.setStatus("ABSENT");
                    return newAttendance;
                });

        if (request.getStartDate().isBefore(workStartTime)
                || request.getStartDate().isEqual(workStartTime)) {
            attendance.setStatus("ACTIVE");
        } else {
            attendance.setStatus("LATE");
        }

        attendance.setStartDate(request.getStartDate());
        attendance.setEndDate(request.getEndDate());

        return attendanceRepository.save(attendance);
    }
    @Override
    public List<Attendance> findAll() {

        return attendanceRepository.findAll();
    }

    @Override
    public List<AttendanceAdminApproveResponse> getAll() {

        List<AttendanceRequest> attendanceRequests = attendanceStaffRequestRepository.findAll();

        return attendanceRequests
                .stream()
                .map(attendanceStaffResponse::toResponse)
                .toList();

    }

    @Override
    public AttendanceRequest createAttendanceStaffRequest(AttendanceRequest attendanceRequest) {

        User user = userRepository.findById(attendanceRequest.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        attendanceRequest.setUser(user);
        attendanceRequest.setApprovedType("PENDING");
        attendanceRequest.setRequestDate(LocalDateTime.now());
        attendanceRequest.setCreatedAt(LocalDateTime.now());

        notificationService.sendMessage(
                attendanceRequest.getRequestType(),
                Notification.builder()
                        .status(PENDING)
                        .message("Attendance request has been created")
                        .timestamp(LocalDateTime.now())
                        .build()
        );

        return attendanceStaffRequestRepository.save(attendanceRequest);
    }
//    @Override
//    public AttendanceRequest createAttendanceStaffRequest(AttendanceRequest attendanceRequest) {
//        userRepository.findById(attendanceRequest.getUser().getId())
//                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
//
//        attendanceRequest.setReason(attendanceRequest.getReason());
//        attendanceRequest.setRequestType(attendanceRequest.getRequestType());
//        attendanceRequest.setApprovedType("PENDING");
//        attendanceRequest.setRequestDate(LocalDateTime.now());
//        attendanceRequest.setCreatedAt(LocalDateTime.now());
//
////        Notification notification = new Notification(
////                STR."New attendance request from user ID: \{attendanceRequest.getUser().getId()}",
////                "ATTENDANCE_REQUEST",
////                LocalDateTime.now()
////        );
////
////        messagingTemplate.convertAndSend("/topic/admin-notifications", notification);
//        return attendanceStaffRequestRepository.save(attendanceRequest);
//    }

    @Override
    public List<AttendanceRequest> GetAllAttendanceRequests() {
        return  attendanceStaffRequestRepository.findAll();
    }

    @Override
    public AttendanceRequest approveAttendanceStaffRequest(UUID id, AttendanceRequest request) {

        AttendanceRequest existingRequest = attendanceStaffRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance request not found"));

        existingRequest.setApprovedType(request.getApprovedType());
        existingRequest.setRejectReason(request.getRejectReason());
        existingRequest.setApprovedDate(LocalDateTime.now());
        existingRequest.setApproveId(request.getApproveId());
        existingRequest.setUpdatedAt(LocalDateTime.now());

        return attendanceStaffRequestRepository.save(existingRequest);
    }

    @Scheduled(cron = "0 30 17 * * MON-SAT", zone = "Asia/Phnom_Penh")
    public void markAbsentAtFiveThirtyPM() {
        LocalDate today = LocalDate.now();
        List<User> users = userRepository.findAll();
        for (User user : users) {
            boolean exists = attendanceRepository
                    .existsByUserIdAndWorkDate(user.getId(), today);
            if (!exists) {
                Attendance attendance = new Attendance();
                attendance.setUser(user);
                attendance.setWorkDate(today);
                attendance.setStatus("ABSENT");
                attendanceRepository.save(attendance);
            }
        }
    }

}