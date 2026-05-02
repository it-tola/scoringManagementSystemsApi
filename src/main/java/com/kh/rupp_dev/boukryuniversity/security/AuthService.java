package com.kh.rupp_dev.boukryuniversity.security;

import com.kh.rupp_dev.boukryuniversity.dto.request.AuthRequest;
import com.kh.rupp_dev.boukryuniversity.dto.request.ResetPasswordRequest;
import com.kh.rupp_dev.boukryuniversity.dto.request.UserRequest;
import com.kh.rupp_dev.boukryuniversity.dto.request.VerifyOtpRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.UserResponse;
import com.kh.rupp_dev.boukryuniversity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;
import java.util.UUID;

public interface AuthService {

	/**
	 * Register new User with fullName , email and Password
	 * @param request
	 * @return UserResponse
	 */
	UserResponse register(UserRequest request);

	/**
	 * Login account with email and password
 	 * @param request
	 * @return UserResponse
	 */
	UserResponse login(AuthRequest request);

	/**
	 * Verify account make sure user email is correct with access token for request
	 * @param token
	 * @return UserResponse
	 */
	UserResponse verifyEmail(String token);

	/**
	 * Send OTP 6 digit number into you email
	 * @param email
	 * @return 6 digit number
	 */
	Map<String, Object> sendOtpResetPassword(String email);

	/**
	 * Verify 6 digit OTP with OTP request by user and then update status isVerifiedOTP for given permission user to update new password
	 * @param userEmail otp
	 * @return
	 */
    Map<String, Object> verifyOtpResetPassword(String token, VerifyOtpRequest request);

    /**
	 * After verify password user can be updated new password with password request
	 * @param resetPasswordRequest
	 * @return
	 */
	UserResponse resetPassword(String token, ResetPasswordRequest request);

	/**
	 * Delete user account with UUID
	 * @param uuid
	 */
	void delete(UUID uuid);

	/**
	 * Retrieve all user has been verified account with pagination
	 */
	Page<UserResponse> findAll(Pageable pageable);

	/**
	 * This method use for set foreign into weak entity set
	 * return Users Object but be care full make sure user is verfied
	 */
	User getUser(UUID uuid);

	void updateStatus(UUID uuid , String status);

	/**
	 * This method use to find user has been authentication. For retrieve foreign key
	 * @return User object
	 */
	User getUserAuthenticated();
	
	/**
	 * Setup Google Authenticator (TOTP) for the authenticated user
	 * @return QR Code URI and Base64 encoded image
	 */
	Map<String, Object> setupTotp();

	/**
	 * Verify TOTP code to complete setup and enable 2FA
	 * @param code 6 digit google authenticator code
	 */
	Map<String, Object> verifyTotp(int code);

	/**
	 * Login account with email, password AND TOTP code
	 * @param request
	 * @param totpCode
	 * @return UserResponse
	 */
	UserResponse loginWithTotp(AuthRequest request, int totpCode);
}
