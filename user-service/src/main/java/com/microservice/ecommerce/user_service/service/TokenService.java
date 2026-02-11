package com.microservice.ecommerce.user_service.service;

import com.microservice.ecommerce.user_service.model.RefreshToken;
import com.microservice.ecommerce.user_service.repository.RefreshTokenRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenService {
		RefreshTokenRepository repos;

		@NonFinal
		@Value("${JWT.REFRESH_TOKEN}")
		protected long VALID_REFRESH;

		protected String generateSecureToken() {
				SecureRandom secureRandom = new SecureRandom();
				byte[] b = new byte[64];
				secureRandom.nextBytes(b);
				return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
		}

		@Transactional
		public RefreshToken createRefreshToken(Long userId) {
				repos.revokeAllForUserId(userId);
				String token = generateSecureToken();
				Instant createAt = Instant.now();
				// day
				Instant expiryDate = createAt.plus(VALID_REFRESH, ChronoUnit.DAYS);
				RefreshToken refreshToken = RefreshToken.builder()
								.token(token)
								.userId(userId)
								.createAt(createAt)
								.expiryDate(expiryDate)
								.revoked(false)
								.build();

				refreshToken = repos.save(refreshToken);
				return refreshToken;
		}

		public RefreshToken verifyExpiration(RefreshToken token) {
				if (token.getExpiryDate().isBefore(Instant.now())) {
						token.setRevoked(true);
						repos.save(token);
						return null;
				}
				return token;
		}

		@Transactional(readOnly = true)
		public RefreshToken getRefreshToken(String token) {
				Optional<RefreshToken> refreshToken1 = repos.findByToken(token);
				if (refreshToken1.isPresent() == false) return null;
				return verifyExpiration(refreshToken1.get());
		}

		public void updateRefreshToken(String token) {
				Optional<RefreshToken> refreshToken1 = repos.findByToken(token);
				if (refreshToken1.isPresent() == false) return;
				RefreshToken rToken = refreshToken1.get();
				rToken.setRevoked(true);
				repos.save(rToken);
		}
}
