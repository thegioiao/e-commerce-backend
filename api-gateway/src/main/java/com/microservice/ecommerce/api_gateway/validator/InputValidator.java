package com.microservice.ecommerce.api_gateway.validator;

import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;

public class InputValidator {

		public static void rejectIfEmpty(Object value, String fieldName) {
				if (value == null || (value instanceof String s && s.trim().isEmpty())) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_ARGUMENT, fieldName + " cannot be empty");
				}
		}

		public static void validatePassword(String password) {
				rejectIfEmpty(password, "Password");
				// Regex: Ít nhất 6 ký tự, có chữ và số
				String pattern = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$";
				if (!password.matches(pattern)) {
						throw new AppGrpcException(
										ErrorCodeGrpc.INVALID_ARGUMENT,
										"Password must be at least 6 characters and contain letters and numbers");
				}
		}

		// Kiểm tra Độ tuổi (Ví dụ: phải trên 18)
		public static void validateAge(LocalDate birthDate, int minAge) {
				rejectIfEmpty(birthDate, "Ngày sinh");
				if (Period.between(birthDate, LocalDate.now()).getYears() < minAge) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_ARGUMENT, "Bạn phải trên " + minAge + " tuổi");
				}
		}

		//  Kiểm tra định dạng DateTime (Ví dụ: không được là tương lai)
		public static void validateNotFuture(LocalDate date, String fieldName) {
				if (date != null && date.isAfter(LocalDate.now())) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_ARGUMENT, fieldName + " không thể là ngày ở tương lai");
				}
		}

		public static void validateEmail(String email) {
				rejectIfEmpty(email, "Email");
				String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
				if (!email.matches(emailRegex)) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_ARGUMENT, "Email is invalid");
				}
		}

		public static void validateDateRange(String startDateStr, String endDateStr) {
				try {
						LocalDate start = LocalDate.parse(startDateStr); // Mặc định ISO_LOCAL_DATE (yyyy-MM-dd)
						LocalDate end = LocalDate.parse(endDateStr);

						if (start.isAfter(end)) {
								throw new AppGrpcException(ErrorCodeGrpc.INVALID_ARGUMENT, "Ngày bắt đầu không được sau ngày kết thúc");
						}
				} catch (DateTimeParseException e) {
						throw new AppGrpcException(ErrorCodeGrpc.INVALID_ARGUMENT, "Định dạng ngày không hợp lệ (yyyy-MM-dd)");
				}
		}
}
