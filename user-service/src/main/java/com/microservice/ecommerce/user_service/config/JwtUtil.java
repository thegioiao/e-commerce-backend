package com.microservice.ecommerce.user_service.config;

import com.microservice.ecommerce.user_service.dto.UserAuthInfo;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JwtUtil {
		@NonFinal
		@Value("${JWT.SECRET}")
		protected String SECRET;

		@NonFinal
		@Value("${JWT.VALID}")
		protected long VALID;

		public String generateToken(UserAuthInfo user) {
				String jwtID = UUID.randomUUID().toString();
				String email = user.getEmail();
				JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
				JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
								.subject(email)
								.issuer("quangphuc.com")
								.issueTime(new Date())
								.expirationTime(
												new Date(Instant.now().plus(VALID, ChronoUnit.SECONDS).toEpochMilli()))
								.jwtID(jwtID)
								.claim("email", user.getEmail())
								.claim("userId", user.getId())
								.claim("role", user.getRoleName())
								.build();

				Payload payload = new Payload(jwtClaimsSet.toJSONObject());
				JWSObject jwsObject = new JWSObject(jwsHeader, payload);

				try {
						jwsObject.sign(new MACSigner(SECRET.getBytes()));
						return jwsObject.serialize();
				} catch (Exception e) {

						log.error("Can not creat token", e);
						throw new RuntimeException(e);
				}
		}

		public SignedJWT verifyToken(String token) throws JOSEException, ParseException {
				JWSVerifier verifier = new MACVerifier(SECRET.getBytes());
				SignedJWT signedJWT = SignedJWT.parse(token);
				Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
				var verified = signedJWT.verify(verifier);
				if (!(verified && expiryTime.after(new Date()))) throw new RuntimeException("Unauthenticated");

				return signedJWT;
		}

		public Boolean isTokenValid(String token) throws JOSEException, ParseException {
				JWSVerifier verifier = new MACVerifier(SECRET.getBytes());
				SignedJWT signedJWT = SignedJWT.parse(token);
				Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
				var verified = signedJWT.verify(verifier);
				if (!(verified && expiryTime.after(new Date()))) return false;

				return true;
		}
}
