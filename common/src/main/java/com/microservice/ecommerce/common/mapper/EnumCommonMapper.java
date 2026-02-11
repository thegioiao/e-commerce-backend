package com.microservice.ecommerce.common.mapper;

import com.microservice.ecommerce.common.constant.OrderStatus;
import com.microservice.ecommerce.grpc.common.v1.OrderStatusProto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EnumCommonMapper {

		default OrderStatusProto toProtoStatus(OrderStatus javaStatus) {
				if (javaStatus == null) {
						return OrderStatusProto.ORDER_STATUS_UNKNOWN;
				}

				switch (javaStatus) {
						case UNKNOWN:
								return OrderStatusProto.ORDER_STATUS_UNKNOWN;

						case PENDING:
								return OrderStatusProto.PENDING;
						case CONFIRMED:
								return OrderStatusProto.CONFIRMED;
						case SHIPPING:
								return OrderStatusProto.SHIPPING;
						case COMPLETED:
								return OrderStatusProto.COMPLETED;
						case CANCELLED:
								return OrderStatusProto.CANCELLED;
						case RETURNED:
								return OrderStatusProto.RETURNED;

						case RETURN_REQUESTED:
								return OrderStatusProto.RETURN_REQUESTED;
						case INVENTORY_RESERVED:
								return OrderStatusProto.INVENTORY_RESERVED;
						case PAYMENT_PENDING:
								return OrderStatusProto.PAYMENT_PENDING;
						case PAID:
								return OrderStatusProto.PAID;
						case CREATED:
								return OrderStatusProto.CREATED;
						case STOCK_RESERVED:
								return OrderStatusProto.STOCK_RESERVED;
						case FAILED:
								return OrderStatusProto.FAILED;
						case SHIPPED:
								return OrderStatusProto.SHIPPED;
						case DELIVERED:
								return OrderStatusProto.DELIVERED;

						default:
								return OrderStatusProto.ORDER_STATUS_UNKNOWN;
				}
		}

		default OrderStatus fromProtoStatus(OrderStatusProto proto) {
				if (proto == null) {
						return OrderStatus.UNKNOWN;
				}

				switch (proto) {
						case ORDER_STATUS_UNKNOWN:
								return OrderStatus.UNKNOWN;

						case PENDING:
								return OrderStatus.PENDING;
						case CONFIRMED:
								return OrderStatus.CONFIRMED;
						case SHIPPING:
								return OrderStatus.SHIPPING;
						case COMPLETED:
								return OrderStatus.COMPLETED;
						case CANCELLED:
								return OrderStatus.CANCELLED;
						case RETURNED:
								return OrderStatus.RETURNED;

						case RETURN_REQUESTED:
								return OrderStatus.RETURN_REQUESTED;
						case INVENTORY_RESERVED:
								return OrderStatus.INVENTORY_RESERVED;
						case PAYMENT_PENDING:
								return OrderStatus.PAYMENT_PENDING;
						case PAID:
								return OrderStatus.PAID;
						case CREATED:
								return OrderStatus.CREATED;
						case STOCK_RESERVED:
								return OrderStatus.STOCK_RESERVED;
						case FAILED:
								return OrderStatus.FAILED;
						case SHIPPED:
								return OrderStatus.SHIPPED;
						case DELIVERED:
								return OrderStatus.DELIVERED;

						case UNRECOGNIZED:
						default:
								return OrderStatus.UNKNOWN;
				}
		}
}
