package com.microservice.ecommerce.common.constant;

public enum OrderStatus {
		UNKNOWN,
		PENDING, // Đang chờ xử lý
		CONFIRMED, // Đã xác nhận
		SHIPPING, // Đang giao
		COMPLETED, // Giao thành công
		CANCELLED, // Đã hủy
		RETURNED, // Trả hàng
		RETURN_REQUESTED,
		INVENTORY_RESERVED,
		PAYMENT_PENDING,
		PAID,
		CREATED,
		STOCK_RESERVED,
		FAILED,
		SHIPPED,
		DELIVERED
}
