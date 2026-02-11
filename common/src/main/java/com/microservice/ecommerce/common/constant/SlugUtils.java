package com.microservice.ecommerce.common.constant;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public class SlugUtils {

		public static String toSlug(String input) {
				if (input == null || input.isEmpty()) {
						return "";
				}

				// 1. Chuyển sang chữ thường
				String slug = input.toLowerCase(Locale.ENGLISH);

				// 2. Loại bỏ dấu tiếng Việt và các ký tự unicode đặc biệt
				slug = Normalizer.normalize(slug, Normalizer.Form.NFD);
				Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
				slug = pattern.matcher(slug).replaceAll("");

				// 3. Thay thế chữ 'đ' (vì Normalizer không xử lý được chữ đ)
				slug = slug.replace('đ', 'd').replace('Đ', 'd');

				// 4. Loại bỏ các ký tự không phải chữ cái hoặc số (trừ khoảng trắng)
				slug = slug.replaceAll("[^a-z0-9\\s]", "");

				// 5. Thay thế khoảng trắng thành dấu gạch ngang
				slug = slug.replaceAll("\\s+", "-");

				// 6. Loại bỏ dấu gạch ngang dư thừa ở đầu và cuối
				slug = slug.replaceAll("(^-+)|(-+$)", "");

				return slug;
		}
}
