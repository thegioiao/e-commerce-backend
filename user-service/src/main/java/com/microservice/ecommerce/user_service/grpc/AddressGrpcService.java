package com.microservice.ecommerce.user_service.grpc;

import com.google.protobuf.Empty;
import com.microservice.ecommerce.common.exception.AppGrpcException;
import com.microservice.ecommerce.common.exception.ErrorCodeGrpc;
import com.microservice.ecommerce.common.security.GrpcAuthServerInterceptor;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressList;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressRequest;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressResponse;
import com.microservice.ecommerce.user_service.grpc.addresses.AddressServiceGrpc.AddressServiceImplBase;
import com.microservice.ecommerce.user_service.grpc.addresses.UserIdRequest;
import com.microservice.ecommerce.user_service.mapper.AddressMapper;
import com.microservice.ecommerce.user_service.model.AddressEntity;
import com.microservice.ecommerce.user_service.model.UserEntity;
import com.microservice.ecommerce.user_service.repository.AddressRepository;
import com.microservice.ecommerce.user_service.repository.UserRepository;
import io.grpc.stub.StreamObserver;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService(interceptors = GrpcAuthServerInterceptor.class)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AddressGrpcService extends AddressServiceImplBase {

		AddressRepository service;
		AddressMapper addressMapper;
		UserRepository uRepository;

		@Override
		public void createAddress(AddressRequest request, StreamObserver<AddressResponse> observer) {

				UserEntity user = uRepository
								.findById(request.getUserId())
								.orElseThrow(() -> new AppGrpcException(ErrorCodeGrpc.USER_NOT_EXISTED));
				log.info("Address : {} AddressGrpcService", request.getAddress());
				AddressEntity address = new AddressEntity();
				address = addressMapper.toEntity(request);
				// Xóa địa chỉ mặc định cũ nếu địa chỉ mới là mặc định
				if (address.getDefaultAddress()) {
						service.clearDefaultAddress(user.getId());
				}

				address.setUser(user);
				address = service.save(address);

				AddressResponse response = addressMapper.toResponse(address);
				observer.onNext(response);
				observer.onCompleted();
		}

		@Override
		public void listAddress(Empty request, StreamObserver<AddressList> observer) {
				List<AddressEntity> addresses = service.findAll();
				AddressList.Builder listBuilder = AddressList.newBuilder();
				List<AddressResponse> items = addressMapper.toListResponse(addresses);
				listBuilder.addAllAddresses(items);
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}

		@Override
		public void listAddressByUserId(UserIdRequest request, StreamObserver<AddressList> observer) {
				List<AddressEntity> addresses = service.findByUserId(request.getUserId());
				AddressList.Builder listBuilder = AddressList.newBuilder();
				List<AddressResponse> items = addressMapper.toListResponse(addresses);
				listBuilder.addAllAddresses(items);
				observer.onNext(listBuilder.build());
				observer.onCompleted();
		}
}
