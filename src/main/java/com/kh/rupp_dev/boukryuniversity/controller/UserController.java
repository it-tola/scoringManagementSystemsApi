package com.kh.rupp_dev.boukryuniversity.controller;

import com.kh.rupp_dev.boukryuniversity.dto.request.*;
import com.kh.rupp_dev.boukryuniversity.payload.MultipleResponse;
import com.kh.rupp_dev.boukryuniversity.payload.SingleResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.UserResponse;
import com.kh.rupp_dev.boukryuniversity.security.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(path = "/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    @Operation(summary = "Send reset password otp for changing password.")
    @PostMapping("/send-otp")
    public ResponseEntity<SingleResponse<Map<String , Object>>> sendOtp(@RequestBody Map<String , String> email) {
        var response = authService.sendOtpResetPassword(email.get("email"));
        return ResponseEntity.ok(SingleResponse.success("Password reset email sent. Check your inbox.", response));
    }

    @Operation(summary = "Verify 6 digit number from email for changing new password.")
    @PostMapping("/verify-otp")
    public ResponseEntity<SingleResponse<Map<String , Object>>> verifyOtp(HttpServletRequest servletRequest,@Valid @RequestBody VerifyOtpRequest request) {
        String jwtToken = servletRequest.getHeader("Authorization");
        String token = jwtToken.substring("Bearer ".length());
        var response = authService.verifyOtpResetPassword(token ,request);
        return ResponseEntity.ok(SingleResponse.success("Reset Password successful!", response));
    }

    @Operation(summary = "Update new password before verify opt from email.")
    @PostMapping("/reset-password")
    public ResponseEntity<SingleResponse<UserResponse>> resetPassword(HttpServletRequest request,@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
        String jwtToken =  request.getHeader("Authorization");
        String token = jwtToken.substring("Bearer ".length());
        var response = authService.resetPassword(token , resetPasswordRequest);
        return ResponseEntity.ok(SingleResponse.success("Reset Password successful!", response));
    }

    @Operation(summary = "Delete user account with UUID.")
    @DeleteMapping("/{uuid}")
    public ResponseEntity<SingleResponse<Void>> delete(@PathVariable UUID uuid) {
        authService.delete(uuid);
        return ResponseEntity.ok(SingleResponse.success("Delete account successfully.", null));
    }

    @Operation(summary = "Retrieve all user with verify email.")
    @GetMapping
    public ResponseEntity<MultipleResponse<UserResponse>> getAll(PaginationRequest request) {
        Page<UserResponse> responses = authService.findAll(request.toPageable());
        return ResponseEntity.ok(MultipleResponse
                .success("Retrieve all user with pagination.",
                        responses));
    }

    @GetMapping("/is-authenticated")
    public boolean isAuthenticated(@CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        return authentication.isAuthenticated();
    }

    @PutMapping("/update-status/{id}")
    public ResponseEntity<SingleResponse<Void>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        authService.updateStatus(id, status);
        return ResponseEntity.ok(SingleResponse.success("Update status successfully.", null));
    }

    @Operation(summary = "Setup TOTP (Google Authenticator) for authenticated user.")
    @GetMapping("/totp/setup")
    public ResponseEntity<SingleResponse<Map<String, Object>>> setupTotp() {
        return ResponseEntity.ok(SingleResponse.success("TOTP setup generated successfully.", authService.setupTotp()));
    }

    @Operation(summary = "Verify TOTP code to complete 2FA setup.")
    @PostMapping("/totp/verify")
    public ResponseEntity<SingleResponse<Map<String, Object>>> verifyTotp(@Valid @RequestBody TotpRequest request) {
        return ResponseEntity.ok(SingleResponse.success("TOTP verified successfully.", authService.verifyTotp(request.getCode())));
    }

    @Operation(summary = "Login with credentials and TOTP code.")
    @PostMapping("/totp/login")
    public ResponseEntity<SingleResponse<UserResponse>> loginWithTotp(
            @Valid @RequestBody AuthRequest request,
            @RequestParam int code) {
        try {
            UserResponse response = authService.loginWithTotp(request, code);
            ResponseCookie cookie = ResponseCookie.from("token" , response.getRefreshToken())
                    .path("/")
                    .httpOnly(true)
                    .secure(false)
                    .maxAge(Duration.ofDays(7))
                    .sameSite("Strict")
                    .build();
            return ResponseEntity.status(HttpStatus.OK)
                    .header(HttpHeaders.SET_COOKIE , cookie.toString())
                    .body(SingleResponse.success("Login successful!", response));
        }catch (AuthenticationException ex) {
            throw new RuntimeException("Invalid username and password.", ex);
        }
    }
}
