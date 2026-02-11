package com.microservice.ecommerce.user_service.service;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
// import org.mapstruct.control.MappingControl.Use;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
public class UserDomainServiceTest {
		@Mock
		UserRepository userRepository;

		@Mock
		PasswordEncoder passwordEncoder;

		@Mock
		TokenService tokenService;

		@Mock
		JwtUtil jwtUtil;

		@InjectMocks
		UserDomainService userDomainService;

		@Mock
		UserEntity mockUser;

		@Mock
		RoleDomainService rlService;

		@Mock
		UserMapper userMapper;

		@BeforeEach
		void setUp() {
				mockUser = new UserEntity();
				mockUser.setId(1L);
				mockUser.setUsername("testuser");
				mockUser.setEmail("test@gmail.com");
				mockUser.setPassword("plainPassword");
				Role mockRole = new Role();
				mockRole.setName("ROLE_USER");
				mockUser.setRole(mockRole);
		}

		@Test
		void save_Success() {
				// Given
				mockUser.setUsername(" TestUser ");
				mockUser.setEmail(" Test@Gmail.Com ");
				mockUser.setPassword("plain");

				when(userRepository.existsByUsername("testuser")).thenReturn(false);
				when(userRepository.existsByEmail("test@gmail.com")).thenReturn(false);
				when(passwordEncoder.encode("plain")).thenReturn("hashedPassword");

				// để chắc chắn entity đi vào save đã được normalize/encode
				when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

				// When
				UserEntity savedUser = userDomainService.save(mockUser);

				// Then
				assertNotNull(savedUser);

				verify(userRepository, times(1)).existsByUsername("testuser");
				verify(userRepository, times(1)).existsByEmail("test@gmail.com");
				verify(passwordEncoder, times(1)).encode("plain");
				verify(userRepository, times(1)).save(any(UserEntity.class));

				assertEquals("testuser", savedUser.getUsername());
				assertEquals("test@gmail.com", savedUser.getEmail());
				assertEquals("hashedPassword", savedUser.getPassword());
				assertNull(savedUser.getId()); // do save() set null
		}

		@Test
		void save_ThrowsException_WhenUserExists() {
				// Given

				mockUser.setUsername("testuser");
				mockUser.setEmail("test@gmail.com");

				when(userRepository.existsByUsername("testuser")).thenReturn(true);

				// When & Then
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> userDomainService.save(mockUser));

				assertEquals(ErrorCodeGrpc.USER_EXISTED, ex.getErrorCode());

				verify(userRepository, times(1)).existsByUsername("testuser");
				verify(userRepository, never()).existsByEmail(anyString());
				verify(userRepository, never()).save(any());
		}

		@Test
		void save_ThrowsException_WhenEmailExists() {

				mockUser.setUsername("testuser");
				mockUser.setEmail("test@gmail.com");

				when(userRepository.existsByUsername("testuser")).thenReturn(false);
				when(userRepository.existsByEmail("test@gmail.com")).thenReturn(true);

				// When & Then
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> userDomainService.save(mockUser));

				assertEquals(ErrorCodeGrpc.USER_EXISTED, ex.getErrorCode());

				verify(userRepository, times(1)).existsByUsername("testuser");
				verify(userRepository, times(1)).existsByEmail("test@gmail.com");
				verify(userRepository, never()).save(any());
		}

		@Test
		void login_Success() {
				// Given
				String username = "testuser";
				String rawPassword = "plainPassword";
				String encodedPassword = "hashedPassword";

				mockUser.setPassword(encodedPassword);
				UserAuthInfo mockInfo = new UserAuthInfo();

				// Chú ý: findUserByKeyword bên trong login thường gọi userRepository.findByUsername
				when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(mockUser));
				when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(true);
				when(userMapper.toUserAuthInfo(any(UserEntity.class))).thenReturn(mockInfo);

				RefreshToken mockRfToken = new RefreshToken();
				mockRfToken.setToken("refresh-token-123");

				when(tokenService.createRefreshToken(1L)).thenReturn(mockRfToken);
				when(jwtUtil.generateToken(any(UserAuthInfo.class))).thenReturn("access-token-123");

				// When
				LoginResult result = userDomainService.login(username, rawPassword);

				// Then
				assertNotNull(result);
				assertEquals("access-token-123", result.getAccessToken());
				assertEquals("refresh-token-123", result.getRefreshToken());

				verify(tokenService).createRefreshToken(1L);
				verify(jwtUtil).generateToken(mockInfo);
		}

		@Test
		void login_ShouldThrowException_WhenUserNotFound() {
				// GIVEN
				String username = "nonexistentuser";
				String password = "anyPassword";

				when(userRepository.findByUsername(username.toLowerCase())).thenReturn(Optional.empty());

				// WHEN & THEN
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> {
						userDomainService.login(username, password);
				});

				assertEquals(ErrorCodeGrpc.USER_NOT_EXISTED, ex.getErrorCode());
				verify(passwordEncoder, never()).matches(anyString(), anyString());
				verify(jwtUtil, never()).generateToken(any());
		}

		@Test
		void login_ShouldThrowException_WhenPasswordIsIncorrect() {
				// GIVEN
				String username = "phuc";
				String rawPassword = "wrong_password";
				String encodedPasswordInDb = "encoded_hash";
				String email = "phuc@gmail.com";
				UserEntity mockUser = new UserEntity();
				mockUser.setUsername(username);
				mockUser.setPassword(encodedPasswordInDb);
				mockUser.setEmail(email);
				// Sử dụng username.toLowerCase()
				when(userRepository.findByUsername(username.toLowerCase())).thenReturn(Optional.of(mockUser));

				// Stub chính xác cặp password cần so khớp
				when(passwordEncoder.matches(rawPassword, encodedPasswordInDb)).thenReturn(false);

				// WHEN & THEN
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> {
						userDomainService.login(username, rawPassword);
				});

				assertEquals(ErrorCodeGrpc.USER_NOT_EXISTED, ex.getErrorCode());
				verify(jwtUtil, never()).generateToken(any());
		}

		@Test
		void refresh_Success() {
				// Given
				String rfTokenStr = "valid-refresh-token";
				RefreshToken mockRfToken = new RefreshToken();
				mockRfToken.setUserId(mockUser.getId());

				mockRfToken.setToken(rfTokenStr);

				Role mockRole = new Role();
				mockRole.setName("ROLE_USER");

				UserEntity mockUserWithRole = new UserEntity();
				mockUserWithRole.setId(mockUser.getId());
				mockUserWithRole.setEmail(mockUser.getEmail());
				mockUserWithRole.setFullName(mockUser.getFullName());
				mockUserWithRole.setRole(mockRole);

				// thiet lap hanh vi cua mock
				when(tokenService.getRefreshToken(rfTokenStr)).thenReturn(mockRfToken);
				when(userRepository.findById(mockUser.getId())).thenReturn(Optional.of(mockUserWithRole));

				when(jwtUtil.generateToken(any(UserAuthInfo.class))).thenReturn("new-access-token");

				// When thực thi hàm refresh
				LoginResult result = userDomainService.refresh("old-access-token", rfTokenStr);

				// Then kiểm tra kết quả
				assertNotNull(result);
				assertEquals("new-access-token", result.getAccessToken());
				assertEquals(rfTokenStr, result.getRefreshToken());
				assertEquals("test@gmail.com", result.getUser().getEmail());

				// Xác minh các hàm phụ thuộc được gọi đúng 1 lần
				verify(tokenService, times(1)).getRefreshToken(rfTokenStr);
				verify(userRepository, times(1)).findById(1L);
				verify(jwtUtil, times(1)).generateToken(any());
		}

		@Test
		void refresh_ReturnNull_WhenRefreshTOkenNotFound() {
				// Given
				String rfTokenStr = "non-existent-refresh-token";

				when(tokenService.getRefreshToken(rfTokenStr)).thenReturn(null);

				// When

				LoginResult result = userDomainService.refresh("some-access-token", rfTokenStr);
				// Then
				assertNull(result);

				// Double check: verify that dependent methods were never called
				verify(userRepository, never()).findById(any());
				verify(jwtUtil, never()).generateToken(any());
		}

		@Test
		void refresh_ReturnNull_WhenUserNotFound() {

				// given Token hợp lệ nhưng user không tồn tại
				String rfTokenStr = "valid-refresh-token";
				RefreshToken mockRfToken = new RefreshToken();
				mockRfToken.setUserId(999L); // userId không tồn tại
				mockRfToken.setToken(rfTokenStr);

				when(tokenService.getRefreshToken(rfTokenStr)).thenReturn(mockRfToken);
				when(userRepository.findById(999L)).thenReturn(Optional.empty());

				// when
				LoginResult result = userDomainService.refresh("some-access-token", rfTokenStr); // hàm trả về null
				// then
				assertNull(result);
				verify(userRepository, times(1)).findById(999L);
				verify(jwtUtil, never()).generateToken(any());
		}

		@Test
		void deleteUser_Success() {
				// Given
				Long userId = 1L;

				// When
				userDomainService.deleteUser(userId);

				// Then
				verify(userRepository, times(1)).deleteById(userId);
		}

		@Test
		void listUsers_FirstPage_NoKeyword_HasNext() {
				int pageSize = 2;

				// Giả lập 3 phần tử được tạo

				List<UserEntity> mockUsers =
								List.of(createMockUser(1L, "user1"), createMockUser(2L, "user2"), createMockUser(3L, "user3"));

				when(userRepository.findFirstPage(any(Pageable.class))).thenReturn(mockUsers);
				// When
				var result = userDomainService.listUsers("", null, pageSize);
				// Then
				assertEquals(pageSize, result.getContent().size());
				assertTrue(result.getHasNext());
				assertEquals("2", result.getLastId());
				verify(userRepository, times(1)).findFirstPage(any(Pageable.class));
		}

		@Test
		void listUsers_SecondPage_WithKeyword_NoNext() {
				int pageSize = 2;
				String keyword = "test";
				String pageToken = "2";
				// Giả lập 2 phần tử được tạo
				List<UserEntity> mockUsers = List.of(createMockUser(3L, "testuser3"), createMockUser(4L, "testuser4"));

				when(userRepository.searchUsers(eq(keyword), anyLong(), any(Pageable.class)))
								.thenReturn(mockUsers);
				// When
				var result = userDomainService.listUsers(keyword, pageToken, pageSize);
				// Then
				assertEquals(2, result.getContent().size());
				assertFalse(result.getHasNext());
				assertEquals("", result.getLastId());
				verify(userRepository, times(1)).searchUsers(anyString(), anyLong(), any(Pageable.class));
		}

		@Test
		void listUsers_WithNextPage_ShouldTrimList() {
				int pageSize = 2;
				// Giả lập trả về 3 phần tử khi yêu cầu 2
				List<UserEntity> mockUsers =
								new ArrayList<>(List.of(createMockUser(1L, "u1"), createMockUser(2L, "u2"), createMockUser(3L, "u3")));

				when(userRepository.findFirstPage(any())).thenReturn(mockUsers);

				var result = userDomainService.listUsers(null, null, pageSize);

				assertEquals(2, result.getContent().size()); // Đã bị subList cắt còn 2
				assertTrue(result.getHasNext());
				assertEquals("2", result.getLastId()); // ID của phần tử thứ 2 (cuối danh sách sau khi cắt)
		}

		// Hàm hỗ trợ tạo nhanh UserEntity
		private UserEntity createMockUser(Long id, String username) {
				UserEntity user = new UserEntity();
				user.setId(id);
				user.setUsername(username);
				return user;
		}

		@Test
		void getUserById_UserExists() {
				// Given
				Long userId = 1L;
				when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));

				// When
				UserEntity user = userDomainService.getUserById(userId);

				// Then
				assertNotNull(user);
				assertEquals(userId, user.getId());
		}

		@Test
		void getUserById_UserNotFound() {
				// Given
				Long userId = 999L;
				when(userRepository.findById(userId)).thenReturn(Optional.empty());

				// When & Then
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> {
						userDomainService.getUserById(userId);
				});

				assertEquals(ErrorCodeGrpc.USER_NOT_EXISTED, ex.getErrorCode());
		}

		@Test
		void changePassword_Success() {
				// Given
				String username = "testuser";
				String oldPassword = "oldPassword";
				String newPassword = "newPassword";
				String encodedOldPassword = "encodedOldPassword";
				String encodedNewPassword = "encodedNewPassword";

				mockUser.setPassword(encodedOldPassword);

				when(userRepository.findUser(username)).thenReturn(Optional.of(mockUser));
				when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(true);
				when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);
				when(userRepository.save(any(UserEntity.class))).thenReturn(mockUser);

				// When
				userDomainService.changePassword(oldPassword, newPassword, username);

				// Then
				verify(userRepository, times(1)).findUser(username);
				verify(passwordEncoder, times(1)).matches(oldPassword, encodedOldPassword);
				verify(passwordEncoder, times(1)).encode(newPassword);
				verify(userRepository, times(1)).save(mockUser);
				assertEquals(encodedNewPassword, mockUser.getPassword());
		}

		@Test
		void changePassword_UserNotFound() {
				// Given
				String username = "nonexistentuser";
				String oldPassword = "anyOldPassword";
				String newPassword = "anyNewPassword";

				when(userRepository.findUser(username)).thenReturn(Optional.empty());

				// When & Then
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> {
						userDomainService.changePassword(oldPassword, newPassword, username);
				});

				assertEquals(ErrorCodeGrpc.USER_NOT_EXISTED, ex.getErrorCode());
				verify(passwordEncoder, never()).matches(anyString(), anyString());
				verify(userRepository, never()).save(any());
		}

		@Test
		void changePassword_IncorrectOldPassword() {
				// Given
				String username = "testuser";
				String oldPassword = "wrongOldPassword";
				String newPassword = "anyNewPassword";
				String encodedOldPassword = "encodedOldPassword";

				mockUser.setPassword(encodedOldPassword);

				when(userRepository.findUser(username)).thenReturn(Optional.of(mockUser));
				when(passwordEncoder.matches(oldPassword, encodedOldPassword)).thenReturn(false);

				// When & Then
				AppGrpcException ex = assertThrows(AppGrpcException.class, () -> {
						userDomainService.changePassword(oldPassword, newPassword, username);
				});

				assertEquals(ErrorCodeGrpc.INVALID_PASSWORD, ex.getErrorCode());
				verify(userRepository, never()).save(any());
		}

		@Test
		void logOut_Success() {
				// Given
				String refreshTokenString = "valid-refresh-token";
				// When
				userDomainService.logOut(refreshTokenString);
				// Then
				verify(tokenService, times(1)).updateRefreshToken(refreshTokenString);
		}
}
