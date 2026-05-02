package com.kh.rupp_dev.boukryuniversity.security.impl;

import com.kh.rupp_dev.boukryuniversity.dto.request.AuthRequest;
import com.kh.rupp_dev.boukryuniversity.dto.request.ResetPasswordRequest;
import com.kh.rupp_dev.boukryuniversity.dto.request.UserRequest;
import com.kh.rupp_dev.boukryuniversity.dto.request.VerifyOtpRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.UserResponse;
import com.kh.rupp_dev.boukryuniversity.entity.RefreshToken;
import com.kh.rupp_dev.boukryuniversity.entity.Role;
import com.kh.rupp_dev.boukryuniversity.entity.User;
import com.kh.rupp_dev.boukryuniversity.constant.RoleName;
import com.kh.rupp_dev.boukryuniversity.constant.Status;
import com.kh.rupp_dev.boukryuniversity.exception.ResourceNotFoundException;
import com.kh.rupp_dev.boukryuniversity.jwt.JwtService;
import com.kh.rupp_dev.boukryuniversity.repository.RoleRepository;
import com.kh.rupp_dev.boukryuniversity.service.RefreshTokenService;
import com.kh.rupp_dev.boukryuniversity.service.TotpService;
import com.kh.rupp_dev.boukryuniversity.utils.Util;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kh.rupp_dev.boukryuniversity.mapper.UserMapper;
import com.kh.rupp_dev.boukryuniversity.repository.UserRepository;
import com.kh.rupp_dev.boukryuniversity.service.EmailService;
import com.kh.rupp_dev.boukryuniversity.security.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final EmailService emailService;
	private final UserMapper userMapper;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;
	private final RoleRepository roleRepository;
	private final RefreshTokenService refreshTokenService;
	private final TotpService totpService;

	@Override
	@Transactional
	public UserResponse register(UserRequest request) {
		return userRepository.findByEmail(request.getEmail())
				.map(this::handleExistingUser)
				.orElseGet(() -> createNewUser(request));
	}

	@Override
	public UserResponse login(AuthRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

		if(!user.isStatus()) {
			log.info("User has been freeze with status: {}" , user.isStatus());
			throw new RuntimeException("User has been freeze with status: " + user.isStatus());
		}

		Authentication authToken;
		try {
			authToken = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							request.getEmail(),
							request.getPassword()));
		} catch (JwtException | AuthenticationException ex) {
			user.setAttempt(user.getAttempt() + 1);
			if (user.getAttempt() >= 5) {
				user.setStatus(false);
				user.setLockTime(java.time.LocalDate.now());
			}
			userRepository.save(user);
			throw ex;
		}

		user.setAttempt(0);
		user.setLockTime(null);
		
		SecurityContextHolder.getContext().setAuthentication(authToken);
		User saved = userRepository.save(user);
		UserResponse response = toResponse(saved);
		response.setVerificationToken(jwtService.generateToken(user.getEmail()));
		return response;
	}

	@Override
	public UserResponse verifyEmail(String token) {
		String userEmail = jwtService.extractEmail(token);
		User user = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + userEmail));
		if (jwtService.isTokenExpiration(token) && !token.equals(user.getVerificationToken())) {
			throw new JwtException("Jwt token is Expiry or isn't correct.");
		}

		if (user.isVerified()) {
			throw new IllegalStateException("User account is already verify.");
		}

		user.setVerificationToken(null);
		user.setVerified(true);
		userRepository.save(user);

		return toResponse(user);
	}

	private UserResponse handleExistingUser(User existingUser) {
		if (existingUser.isVerified()) {
			throw new IllegalStateException("User already exists and is verified");
		}
		String token = jwtService.generateToken(existingUser.getEmail());
		existingUser.setVerificationToken(token);
		userRepository.save(existingUser);
		emailService.sendVerificationEmail(existingUser.getEmail(), token);
		return toResponse(existingUser);
	}

	private UserResponse createNewUser(UserRequest request) {
		User user = userMapper.toEntity(request);
		user.setStatus(true);
		user.setPassword(passwordEncoder.encode(request.getPassword()));

		RefreshToken refresh = refreshTokenService.create();
		refresh.setUser(user);
		user.setRefreshToken(refresh);
		user.setRefreshToken(refresh);
		String token = jwtService.generateToken(user.getEmail());
		user.setVerificationToken(token);
		user.setVerified(false);

		Role role = roleRepository.findByNameAndStatus(request.getRole(), Status.ACTIVE.name())
						.orElseThrow(()-> new ResourceNotFoundException("Role not found with name: " + RoleName.ROLE_STAFF.name()));

		user.setRole(role);
		log.info("New user created: {}", user);
		User saved = userRepository.save(user);
		emailService.sendVerificationEmail(saved.getEmail(), saved.getVerificationToken());
		return toResponse(saved);
	}

	@Override
	public Map<String, Object> sendOtpResetPassword(String email) {
		try {
			String otp = Util.generateOtp();
			emailService.sendOtpResetPassword(email, otp);
			User user = userRepository.findByEmail(email)
					.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
			user.setOtp(otp);
			user.setExpiryOtp(Instant.now().plusSeconds(600));
			log.info("OTP have been you email please check you box.");
			userRepository.save(user);
			return Map.of("email", user.getEmail(), "otp", otp);
		} catch (Exception e) {
			throw new RuntimeException("Something went wrong");
		}
	}

	@Override
	public Map<String, Object> verifyOtpResetPassword(String token, VerifyOtpRequest request) {
		String userEmail = jwtService.extractEmail(token);
		User user = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + userEmail));
		if (request.getOtp() == null || !request.getOtp().equals(user.getOtp())) {
			throw new RuntimeException("OTP is not matching.");
		}
		if (user.getExpiryOtp().isBefore(Instant.now())) {
			throw new RuntimeException("OTP is expired.");
		}
		user.setVerifiedOtp(true);
		user.setOtp(null);
		log.info("OTP verified successfully.");
		userRepository.save(user);
		return Map.of("userEmail", user.getEmail(), "verifiedOtp", user.isVerifiedOtp());
	}

	@Override
	public UserResponse resetPassword(String token, ResetPasswordRequest request) {
		String userEmail = jwtService.extractEmail(token);
		User user = userRepository.findByEmail(userEmail)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + userEmail));

		if (!user.isVerifiedOtp()) {
			throw new RuntimeException("Your OTP is not verified.");
		}

		if (user.getExpiryOtp().isBefore(Instant.now())) {
			user.setVerifiedOtp(false);
			user.setExpiryOtp(null);
			userRepository.save(user);
			throw new RuntimeException("Your OTP is expired you cannot change password.");
		}

		user.setVerifiedOtp(false);
		user.setExpiryOtp(null);
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		log.info("Password have been reset by user email {}.", userEmail);
		userRepository.save(user);
		return toResponse(user);
	}

	@Override
	public void delete(UUID uuid) {
		User user = userRepository.findById(uuid)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + uuid));
		log.info("Delete user with UUID: {}", uuid);
		userRepository.delete(user);
	}

	@Override
	public Page<UserResponse> findAll(Pageable pageable) {
		Page<User> users = userRepository.findAll(pageable);
		return users.map(this::toResponse);
	}

	@Override
	public User getUser(UUID uuid) {
		User user = userRepository.findById(uuid)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with UUID: " + uuid));
		if (!user.isVerified()) {
			throw new RuntimeException("User isn't verified account.");
		}
		return user;
	}

	@Override
	public void updateStatus(UUID uuid, String status) {
		User user = this.findByOrThrow(uuid);
		user.setStatus(Boolean.parseBoolean(status));
		userRepository.save(user);
	}

	@Override
	public User getUserAuthenticated() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        return userRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new UsernameNotFoundException("User not found with Email: " + authentication.getName()));
	}

	@Override
	public Map<String, Object> setupTotp() {
		User user = getUserAuthenticated();
		String secret = totpService.generateSecret();
		user.setTotpSecret(secret);
		userRepository.save(user);

		String qrCodeUri = totpService.getQrCodeUri(user.getEmail(), secret);
		String qrCodeImage = totpService.generateQrCodeImage(qrCodeUri);

		return Map.of("qrCodeUri", qrCodeUri, "qrCodeImage", qrCodeImage);
	}

	@Override
	public Map<String, Object> verifyTotp(int code) {
		User user = getUserAuthenticated();
		if (user.getTotpSecret() == null) {
			throw new RuntimeException("TOTP is not setup for this user.");
		}
		boolean isCodeValid = totpService.verifyCode(user.getTotpSecret(), code);
		if (!isCodeValid) {
			throw new RuntimeException("Invalid TOTP code.");
		}
		user.setTotpEnabled(true);
		userRepository.save(user);
		return Map.of("success", true, "message", "TOTP is successfully enabled.");
	}

	@Override
	public UserResponse loginWithTotp(AuthRequest request, int totpCode) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.getEmail()));

		if(!user.isStatus()) {
			throw new RuntimeException("User has been freeze with status: " + user.isStatus());
		}

		if (!user.isTotpEnabled() || user.getTotpSecret() == null) {
			throw new RuntimeException("TOTP is not enabled for this user. Please use normal login.");
		}

		boolean isCodeValid = totpService.verifyCode(user.getTotpSecret(), totpCode);
		if (!isCodeValid) {
			throw new RuntimeException("Invalid TOTP code.");
		}

		Authentication authToken;
		try {
			authToken = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							request.getEmail(),
							request.getPassword()));
		} catch (io.jsonwebtoken.JwtException | org.springframework.security.core.AuthenticationException ex) {
			user.setAttempt(user.getAttempt() + 1);
			if (user.getAttempt() >= 5) {
				user.setStatus(false); // Lock the user
				user.setLockTime(java.time.LocalDate.now());
			}
			userRepository.save(user);
			throw new RuntimeException("Invalid username and password.", ex);
		}

		user.setAttempt(0);
		user.setLockTime(null);
		
		SecurityContextHolder.getContext().setAuthentication(authToken);
		User saved = userRepository.save(user);
		UserResponse response = toResponse(saved);
		response.setVerificationToken(jwtService.generateToken(user.getEmail()));
		return response;
	}

	private UserResponse toResponse(User user) {
		UserResponse response = userMapper.toResponse(user);
		response.setRefreshToken(user.getRefreshToken().getToken());
		response.setRole(user.getRole().getName());
		return response;
	}

	private User findByOrThrow(UUID uuid) {
		return userRepository.findById(uuid)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with UUID: " + uuid));
	}

}
