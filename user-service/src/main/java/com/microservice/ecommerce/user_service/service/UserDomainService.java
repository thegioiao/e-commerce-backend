package com.microservice.ecommerce.user_service.service;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.response.KeysetResult;
import com.microservice.ecommerce.user_service.config.JwtUtil;
import com.microservice.ecommerce.user_service.dto.LoginResult;
import com.microservice.ecommerce.user_service.dto.UserAuthInfo;
import com.microservice.ecommerce.user_service.mapper.UserMapper;
import com.microservice.ecommerce.user_service.model.RefreshToken;
import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.model.UserEntity;
import com.microservice.ecommerce.user_service.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserDomainService {
		UserRepository userRepository;
		PasswordEncoder passwordEncoder;
		TokenService tokenService;
		JwtUtil jwtUtil;
		RoleDomainService rlService;
		UserMapper userMapper;

		@Transactional
		public UserEntity save(UserEntity user) {
				user.setId(null);
				String normalizedUsername = user.getUsername().trim().toLowerCase();
				String normalizedEmail = user.getEmail().trim().toLowerCase();
				if (userRepository.existsByUsername(normalizedUsername)) {
						throw new AppGrpcException(ErrorCodeGrpc.USER_EXISTED);
				}

				if (userRepository.existsByEmail(normalizedEmail)) {
						throw new AppGrpcException(ErrorCodeGrpc.USER_EXISTED);
				}
				String password = passwordEncoder.encode(user.getPassword());
				user.setPassword(password);
				user.setUsername(normalizedUsername);
				user.setEmail(normalizedEmail);
				return userRepository.save(user);
		}

		@Transactional(readOnly = true)
		public List<UserEntity> findAll() {
				return userRepository.findAll();
		}

		@Transactional(readOnly = true)
		public KeysetResult<UserEntity> listUsers(String keyword, String pageToken, int pageSize) {
				StopWatch sw = new StopWatch("listUsers");
				sw.start("listUsers");
				Long lastId = (pageToken == null || pageToken.isBlank()) ? null : Long.parseLong(pageToken);
				// Lấy dư 1 phần tử để kiểm tra
				Pageable pageable = PageRequest.of(0, pageSize + 1);
				List<UserEntity> users;
				if (keyword != null && !keyword.isBlank()) {
						users = userRepository.searchUsers(keyword, lastId, pageable);
				} else {
						users = (lastId == null)
										? userRepository.findFirstPage(pageable)
										: userRepository.findNextPage(lastId, pageable);
				}
				// Kiểm tra trang kế tiếp
				boolean hasNext = users.size() > pageSize;
				if (hasNext) {
						users = new ArrayList<>(users.subList(0, pageSize));
				}
				// Token cho trang kế tiếp
				String nextToken = users.isEmpty() || !hasNext
								? ""
								: String.valueOf(users.get(users.size() - 1).getId());
				sw.stop();
				log.info(sw.prettyPrint());
				return new KeysetResult<>(users, nextToken, hasNext);
		}

		@Transactional
		public void deleteUser(Long id) {
				userRepository.deleteById(id);
		}

		public UserEntity getUserById(Long id) {
				return userRepository.findById(id).orElseThrow(() -> new AppGrpcException(ErrorCodeGrpc.USER_NOT_EXISTED));
		}

		public Optional<UserEntity> findUserByKeyword(String keyword) {
				// Biểu thức Regex cơ bản để kiểm tra email
				String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";

				if (keyword.matches(emailRegex)) {

						return userRepository.findByEmail(keyword);
				} else {

						return userRepository.findByUsername(keyword);
				}
				// return userRepository.findIdByEmail(emailRegex);
		}

		public LoginResult loginUserSSO(String email, String fullName) {

				UserEntity userOpt = userRepository.findByEmail(email).orElseGet(() -> {
						Role role = rlService.getRole("customer");
						if (role == null) throw new AppGrpcException(ErrorCodeGrpc.NOT_FOUND, "Role not found");

						UserEntity newUser = UserEntity.builder()
										.email(email)
										.fullName(fullName)
										.username(email)
										.password("") // Không dùng password
										.role(role)
										.build();
						UserEntity savedUser = userRepository.save(newUser);
						return savedUser;
				});

				UserAuthInfo info = userMapper.toUserAuthInfo(userOpt);
				RefreshToken refr = tokenService.createRefreshToken(userOpt.getId());
				String refreshTokenString = refr.getToken();
				String accessToken = jwtUtil.generateToken(info);

				LoginResult result = LoginResult.builder()
								.refreshToken(refreshTokenString)
								.accessToken(accessToken)
								.user(info)
								.build();
				return result;
		}

		public LoginResult login(String username, String password) {
				StopWatch sw = new StopWatch("login");
				sw.start("findUser");
				Optional<UserEntity> user = findUserByKeyword(username);
				if (!user.isPresent()) throw new AppGrpcException(ErrorCodeGrpc.USER_NOT_EXISTED);

				UserEntity _user = user.get();
				String encodedPassword = _user.getPassword();
				sw.stop();
				sw.start("checkPassword");
				if (!passwordEncoder.matches(password, encodedPassword)) {
						sw.stop();
						log.info(sw.prettyPrint());
						log.info("Invalid password!");
						throw new AppGrpcException(ErrorCodeGrpc.USER_NOT_EXISTED);
				}

				// if (_user.getFullName() == null) _user.setFullName("");
				UserAuthInfo info = userMapper.toUserAuthInfo(_user);
				sw.stop();
				sw.start("revokeTokens");
				RefreshToken refr = tokenService.createRefreshToken(_user.getId());
				String refreshTokenString = refr.getToken();
				sw.stop();
				sw.start("generateAccessToken");
				String accessToken = jwtUtil.generateToken(info);

				LoginResult result = LoginResult.builder()
								.refreshToken(refreshTokenString)
								.accessToken(accessToken)
								.user(info)
								.build();
				sw.stop();
				log.info(sw.prettyPrint());
				return result;
		}

		@Transactional
		public UserEntity changePassword(String oldPass, String newPass, String username) {
				Optional<UserEntity> user = userRepository.findUser(username.toLowerCase());

				if (!user.isPresent()) throw new AppGrpcException(ErrorCodeGrpc.USER_NOT_EXISTED);

				UserEntity _user = user.get();
				String encodedPassword = _user.getPassword();

				if (!passwordEncoder.matches(oldPass, encodedPassword)) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_PASSWORD);
				}
				String password = passwordEncoder.encode(newPass);
				_user.setPassword(password);
				return userRepository.save(_user);
		}

		@Transactional(readOnly = true)
		public LoginResult refresh(String access_Token, String refreshTokenString) {

				RefreshToken ref = tokenService.getRefreshToken(refreshTokenString);
				if (ref == null) return null;

				Long userId = ref.getUserId();
				Optional<UserEntity> user = userRepository.findById(userId);
				if (!user.isPresent()) return null;

				UserEntity _user = user.get();

				UserAuthInfo info = UserAuthInfo.builder()
								.id(_user.getId())
								.email(_user.getEmail())
								.roleName(_user.getRole().getName())
								.fullName(_user.getFullName())
								.build();

				String accessTokenString = jwtUtil.generateToken(info);
				LoginResult result = LoginResult.builder()
								.refreshToken(refreshTokenString)
								.accessToken(accessTokenString)
								.user(info)
								.build();

				return result;
		}

		@Transactional
		public void logOut(String refreshTokenString) {
				tokenService.updateRefreshToken(refreshTokenString);
		}
}
