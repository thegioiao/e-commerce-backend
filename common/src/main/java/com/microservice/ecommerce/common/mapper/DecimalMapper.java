package com.microservice.ecommerce.common.mapper;

import com.microservice.ecommerce.grpc.common.v1.DecimalValue;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DecimalMapper {
		default BigDecimal fromProto(DecimalValue value) {
				if (value == null || value.equals(DecimalValue.getDefaultInstance())) {
						return null;
				}
				return BigDecimal.valueOf(value.getUnits()).add(BigDecimal.valueOf(value.getNanos(), 9));
		}

		default DecimalValue toProto(BigDecimal value) {
				if (value == null) return null;
				BigDecimal scaled = value.setScale(9, RoundingMode.HALF_UP);
				return DecimalValue.newBuilder()
								.setUnits(scaled.longValue())
								.setNanos(scaled.remainder(BigDecimal.ONE).movePointRight(9).intValue())
								.build();
		}
}
