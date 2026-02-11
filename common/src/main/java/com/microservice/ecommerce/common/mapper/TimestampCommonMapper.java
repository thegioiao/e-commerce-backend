package com.microservice.ecommerce.common.mapper;

import com.google.protobuf.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TimestampCommonMapper {
		default Timestamp toProtoTimestamp(LocalDateTime localDateTime) {
				if (localDateTime == null) return null;
				Instant instant = localDateTime.toInstant(ZoneOffset.UTC);
				return Timestamp.newBuilder()
								.setSeconds(instant.getEpochSecond())
								.setNanos(instant.getNano())
								.build();
		}

		default LocalDateTime fromProtoTimestamp(Timestamp value) {
				if (value == null || value.equals(Timestamp.getDefaultInstance())) {
						return null;
				}

				return LocalDateTime.ofInstant(Instant.ofEpochSecond(value.getSeconds(), value.getNanos()), ZoneOffset.UTC);
		}
}
