package com.microservice.ecommerce.user_service.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.user_service.config.JwtUtil;
import com.microservice.ecommerce.user_service.dto.LoginResult;
import com.microservice.ecommerce.user_service.dto.UserAuthInfo;
import com.microservice.ecommerce.user_service.mapper.UserMapper;
import com.microservice.ecommerce.user_service.model.RefreshToken;
import com.microservice.ecommerce.user_service.model.Role;
import com.microservice.ecommerce.user_service.model.UserEntity;
import com.microservice.ecommerce.user_service.repository.RoleRepository;
import com.microservice.ecommerce.user_service.repository.UserRepository;
import com.microservice.ecommerce.user_service.service.RoleDomainService;
import com.microservice.ecommerce.user_service.service.TokenService;
import com.microservice.ecommerce.user_service.service.UserDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test") // Sử dụng application-test.yml
@Testcontainers
public class UserIntegrationTest {

		// Khởi tạo MySQL Container bằng ServiceConnection (Spring Boot 3.1+)
		@Container
		@ServiceConnection
		static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0.33")
						.withDatabaseName("user_service_grpc")
						.withUsername("test")
						.withPassword("test");

		@Autowired
		private UserDomainService userDomainService;

		@Autowired
		private UserRepository userRepository;

		@Autowired
		private PasswordEncoder passwordEncoder;

		@Autowired
		private RoleRepository roleRepository;

		@MockitoBean
		TokenService tokenService;

		@MockitoBean
		JwtUtil jwtUtil;

		@MockitoBean
		UserMapper userMapper;

		@MockitoBean
		RoleDomainService rlService;

		private Role savedRole;

		@BeforeEach
		void cleanUp() {
				// Xóa sạch DB trước mỗi lần test để đảm bảo tính độc lập
				userRepository.deleteAll();
				roleRepository.deleteAll();

				Role role = new Role();
				role.setName("USER");
				savedRole = roleRepository.save(role);
		}

		@Test
		void testConnection() {
				assertTrue(mysql.isRunning());
		}

		@Test
		void save_Success() {
				// Given: Tạo một UserEntity thật

				UserEntity user = new UserEntity();
				user.setUsername("PhucDev");
				user.setEmail("phuc@gmail.com");
				user.setPassword("123456");
				user.setRole(savedRole);
				// When: Gọi hàm save thực tế (lưu vào MySQL Container)
				UserEntity result = userDomainService.save(user);

				// Then: Kiểm tra dữ liệu trong DB
				assertNotNull(result.getId());
				assertEquals("phucdev", result.getUsername()); // Đã bị lowercase
				assertTrue(passwordEncoder.matches("123456", result.getPassword())); // Mật khẩu đã mã hóa

				// Kiểm tra xem thực sự đã có trong DB chưa
				assertTrue(userRepository.existsByUsername("phucdev"));
		}

		@Test
		void save_ThrowsException_WhenUsernameExists() {
				// Given: Đã có 1 user tồn tại trong DB
				UserEntity existingUser = new UserEntity();
				existingUser.setUsername("phucdev");
				existingUser.setEmail("old@gmail.com");
				existingUser.setPassword("password");
				existingUser.setRole(savedRole);
				userRepository.save(existingUser);

				// User mới trùng username
				UserEntity newUser = new UserEntity();
				newUser.setUsername("PhucDev"); // Trùng khi lowercase
				newUser.setEmail("new@gmail.com");
				newUser.setPassword("password");
				newUser.setRole(savedRole);
				// When & Then: Phải ném lỗi USER_EXISTED
				assertThrows(AppGrpcException.class, () -> {
						userDomainService.save(newUser);
				});
		}

		@Test
		void save_ThrowsException_WhenEmailExists() {
				// Given: Đã có 1 email tồn tại
				UserEntity existingUser = new UserEntity();
				existingUser.setUsername("user1");
				existingUser.setEmail("duplicate@gmail.com");
				existingUser.setPassword("password");
				existingUser.setRole(savedRole);
				userRepository.save(existingUser);

				// User mới trùng email
				UserEntity newUser = new UserEntity();
				newUser.setUsername("user2");
				newUser.setEmail("DUPLICATE@gmail.com");
				newUser.setPassword("password");
				newUser.setRole(savedRole);
				// When & Then
				assertThrows(AppGrpcException.class, () -> {
						userDomainService.save(newUser);
				});
		}

		@Test
		void integrationLogin_Success() {
				// Given: user thật trong DB
				UserEntity user = new UserEntity();
				user.setUsername("loginuser");
				user.setEmail("login@gmail.com");
				user.setPassword(passwordEncoder.encode("secret"));
				user.setRole(savedRole);
				userRepository.saveAndFlush(user);

				// Stub mock dependencies mà login() sẽ dùng
				when(userMapper.toUserAuthInfo(any(UserEntity.class))).thenAnswer(inv -> {
						UserEntity u = inv.getArgument(0);
						return UserAuthInfo.builder()
										.id(u.getId())
										.email(u.getEmail())
										.fullName(u.getFullName())
										.roleName(u.getRole().getName())
										.build();
				});

				when(jwtUtil.generateToken(any(UserAuthInfo.class))).thenReturn("access-abc");

				when(tokenService.createRefreshToken(anyLong())).thenAnswer(inv -> {
						Long userId = inv.getArgument(0);
						RefreshToken t = new RefreshToken();
						t.setUserId(userId);
						t.setToken("refresh-123");
						return t;
				});

				// When
				LoginResult result = userDomainService.login("loginuser", "secret");

				// Then
				assertNotNull(result);
				assertNotNull(result.getAccessToken());
				assertNotNull(result.getRefreshToken());
				assertNotNull(result.getUser());
				assertEquals("login@gmail.com", result.getUser().getEmail());

				assertEquals("access-abc", result.getAccessToken());
				assertEquals("refresh-123", result.getRefreshToken());
		}

		@Test
		void loginUserSSO_shouldCreateNewUser_whenNotExists() {
				String email = "phuc@gmail.com";
				String fullName = "Phuc Dev";

				Role role = new Role();
				role.setName("customer");
				role = roleRepository.save(role);

				when(rlService.getRole("customer")).thenReturn(role);

				when(userMapper.toUserAuthInfo(any(UserEntity.class))).thenAnswer(inv -> {
						UserEntity u = inv.getArgument(0);
						return UserAuthInfo.builder()
										.id(u.getId())
										.email(u.getEmail())
										.fullName(u.getFullName())
										.roleName(u.getRole().getName())
										.build();
				});

				RefreshToken rt = new RefreshToken();
				rt.setUserId(1L); // sẽ overwrite theo userId thật trong stub dưới
				rt.setToken("refresh-123");

				when(tokenService.createRefreshToken(anyLong())).thenAnswer(inv -> {
						Long userId = inv.getArgument(0);
						RefreshToken t = new RefreshToken();
						t.setUserId(userId);
						t.setToken("refresh-123");
						return t;
				});

				when(jwtUtil.generateToken(any(UserAuthInfo.class))).thenReturn("access-abc");

				// when
				LoginResult result = userDomainService.loginUserSSO(email, fullName);

				// then
				assertNotNull(result);
				assertEquals("refresh-123", result.getRefreshToken());
				assertEquals("access-abc", result.getAccessToken());
				assertNotNull(result.getUser());
				assertEquals(email, result.getUser().getEmail());

				// DB thật: user đã được tạo
				UserEntity saved = userRepository.findByEmail(email).orElseThrow();
				assertEquals(email, saved.getUsername());
				assertEquals(fullName, saved.getFullName());
				assertEquals("customer", saved.getRole().getName());

				verify(rlService).getRole("customer");
				verify(tokenService).createRefreshToken(saved.getId());
		}
}
