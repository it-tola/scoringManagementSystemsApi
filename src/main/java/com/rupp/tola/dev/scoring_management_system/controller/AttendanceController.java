package com.rupp.tola.dev.scoring_management_system.controller;

import com.rupp.tola.dev.scoring_management_system.dto.request.AttendanceAdminApproveRequest;
import com.rupp.tola.dev.scoring_management_system.dto.request.AttendanceRequestTimeWork;
import com.rupp.tola.dev.scoring_management_system.dto.request.AttendanceStaffRequest;
import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceAdminApproveResponse;
import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceResponse;
import com.rupp.tola.dev.scoring_management_system.dto.response.AttendanceStaffResponse;
import com.rupp.tola.dev.scoring_management_system.entity.AttendanceRequest;
import com.rupp.tola.dev.scoring_management_system.mapper.AttendanceAdminApproveMapper;
import com.rupp.tola.dev.scoring_management_system.mapper.AttendanceStaffMapper;
import com.rupp.tola.dev.scoring_management_system.mapper.AttendanceStudentControlMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rupp.tola.dev.scoring_management_system.data.SingleResponse;
import com.rupp.tola.dev.scoring_management_system.entity.Attendance;
import com.rupp.tola.dev.scoring_management_system.mapper.AttendanceMapper;
import com.rupp.tola.dev.scoring_management_system.service.AttendanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
public class AttendanceController {

	private final AttendanceService attendanceService;
	private final AttendanceMapper attendanceMapper;
	private final AttendanceStaffMapper attendanceStaffMapper;
	private final AttendanceAdminApproveMapper attendanceAdminApproveMapper;
	private final AttendanceStudentControlMapper attendanceStudentControlMapper;

	@PostMapping
	public ResponseEntity<SingleResponse<AttendanceResponse>> create(
			@RequestBody @Valid AttendanceRequestTimeWork attendanceRequest) {
		Attendance attendance = attendanceMapper.toEntity(attendanceRequest);
		attendance = attendanceService.create(attendance);
		AttendanceResponse attendanceResponse = attendanceMapper.toResponse(attendance);
		return ResponseEntity.ok(SingleResponse.success("request for working successfully",
				attendanceResponse));

	}

	@PostMapping("/staff/attendance/request")
	public ResponseEntity<SingleResponse<AttendanceStaffResponse>> createStaffRequest(@RequestBody @Valid AttendanceStaffRequest attendanceStaffRequest){

	 	AttendanceRequest request = attendanceStaffMapper.toEntity(attendanceStaffRequest);
		request = attendanceService.createAttendanceStaffRequest(request);
		AttendanceStaffResponse attendanceStaffResponse = attendanceStaffMapper.toResponse(request);

		return ResponseEntity.ok(
				SingleResponse.success("request for working successfully", attendanceStaffResponse)
		);
	}

	@PutMapping("/admin/approve/attendance/{id}")
	public ResponseEntity<SingleResponse<AttendanceAdminApproveResponse>> approveAttendanceStaffRequest(
			@PathVariable UUID id, @RequestBody @Valid AttendanceAdminApproveRequest request) {

		AttendanceRequest attendanceRequest = attendanceAdminApproveMapper.toEntity(request);
		attendanceRequest = attendanceService.approveAttendanceStaffRequest(id, attendanceRequest);
		AttendanceAdminApproveResponse response = attendanceAdminApproveMapper.toResponse(attendanceRequest);

		return ResponseEntity.ok(
				SingleResponse.success("approve successfully", response)
		);
	}

	@GetMapping("/admin/view/attendance")
	public ResponseEntity<SingleResponse<List<AttendanceResponse>>> getAll(){

		List<Attendance> attendance =  attendanceService.findAll();
		List<AttendanceResponse> attendanceResponses = attendance
				.stream()
				.map(attendanceMapper::toResponse)
				.toList();

		return ResponseEntity.ok(SingleResponse.success(
				"retrieve data successfully",
				attendanceResponses));
	}
	@GetMapping("/admin/view/attendance/reqest")
	public ResponseEntity<SingleResponse<List<AttendanceStaffResponse>>> findAll(){
		List<AttendanceRequest> attendanceRequests = attendanceService.GetAllAttendanceRequests();
		List<AttendanceStaffResponse>attendanceStaffResponses = attendanceRequests.stream()
				.map(attendanceStaffMapper::toResponse)
				.toList();
		return ResponseEntity.ok(SingleResponse.success("retrieve data successfully..!", attendanceStaffResponses));
	}

	@GetMapping("/getAll/attendance/request")
	public ResponseEntity<SingleResponse<List<AttendanceAdminApproveResponse>>> getAllStaff(){
		List<AttendanceAdminApproveResponse> attendanceStaffResponses = attendanceService.getAll();
		return ResponseEntity.ok(SingleResponse.success("Retried Data successfully", attendanceStaffResponses));
	}
}
