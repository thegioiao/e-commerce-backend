package com.microservice.ecommerce.api_gateway.integration;

import com.microservice.ecommerce.api_gateway.api.ApiPageResponse;
import com.microservice.ecommerce.api_gateway.dto.product.request.ProductSearchCriteria;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductImageResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductVariantResponse;
import com.microservice.ecommerce.api_gateway.exception.BaseGrpcClient;
import com.microservice.ecommerce.api_gateway.mapper.ProductMapper;
import com.microservice.ecommerce.common.grpc.productvariant.GetVariantsByProductIdsRequest;
import com.microservice.ecommerce.common.grpc.productvariant.ProductVariantServiceGrpc;
import com.microservice.ecommerce.common.grpc.v1.product.GetImagesByProductIdsRequest;
import com.microservice.ecommerce.common.grpc.v1.product.ProductImageServiceGrpc;
import com.microservice.ecommerce.grpc.common.v1.PageRequest;
import com.microservice.ecommerce.product_service.grpc.ListProductsRequest;
import com.microservice.ecommerce.product_service.grpc.ProductId;
import com.microservice.ecommerce.product_service.grpc.ProductServiceGrpc;
import com.microservice.ecommerce.product_service.grpc.SearchProductsRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductGrpcClient extends BaseGrpcClient {
		@GrpcClient("product-service")
		private ProductServiceGrpc.ProductServiceBlockingStub productStub;

		@GrpcClient("product-service")
		private ProductImageServiceGrpc.ProductImageServiceBlockingStub imageStub;

		@GrpcClient("product-service")
		private ProductVariantServiceGrpc.ProductVariantServiceBlockingStub variantStub;

		private final ProductMapper productMapper;

		public ApiPageResponse<List<ProductResponse>> getProducts(PageRequest request) {

				return observeCall(() -> {
						ListProductsRequest req =
										ListProductsRequest.newBuilder().setPagination(request).build();
						var rs = productStub.listProducts(req);
						List<ProductResponse> products = rs.getProductsList().stream()
										.map(p -> productMapper.toResponse(p))
										.toList();

						return ApiPageResponse.<List<ProductResponse>>builder()
										.result(products)
										.hasNext(rs.getPagination().getHasNext())
										.nextPageToken(rs.getPagination().getNextPageToken())
										.build();
				});
		}

		public ApiPageResponse<List<ProductResponse>> getSearch(ProductSearchCriteria criteria) {

				SearchProductsRequest.Builder request = SearchProductsRequest.newBuilder();
				PageRequest.Builder pageRequest = PageRequest.newBuilder();
				if (criteria.getProductName() != null) pageRequest.setSearch(criteria.getProductName());

				if (criteria.getPageToken() != null) pageRequest.setPageToken(criteria.getPageToken());
				else pageRequest.setPageToken("");

				pageRequest.setSize(criteria.getPageSize() > 0 ? criteria.getPageSize() : 20);
				request.setPagination(pageRequest.build());

				if (criteria.getCategoryName() != null) request.setCategoryName(criteria.getCategoryName());

				if (criteria.getMaxPrice() != null) request.setMaxPrice(criteria.getMaxPrice());

				if (criteria.getMinPrice() != null) request.setMinPrice(criteria.getMinPrice());

				return observeCall(() -> {
						var rs = productStub.searchProducts(request.build());
						List<ProductResponse> products = rs.getProductsList().stream()
										.map(p -> productMapper.toResponse(p))
										.toList();
						return ApiPageResponse.<List<ProductResponse>>builder()
										.result(products)
										.hasNext(rs.getPagination().getHasNext())
										.nextPageToken(rs.getPagination().getNextPageToken())
										.build();
				});
		}

		public ProductResponse getProductInfo(Long id) {
				return observeCall(() -> {
						ProductId productId = ProductId.newBuilder().setId(id).build();
						var rs = productStub.getProduct(productId);
						return productMapper.toResponse(rs);
				});
		}

		public List<ProductImageResponse> getProductImages(List<Long> productIds) {
				return observeCall(() -> {
						GetImagesByProductIdsRequest request = GetImagesByProductIdsRequest.newBuilder()
										.addAllProductIds(productIds)
										.build();
						var rs = imageStub.getImagesByProductIds(request); // getImagesByProductIds
						return productMapper.toListImages(rs.getItemsList());
				});
		}

		public List<ProductVariantResponse> getProductVariants(List<Long> productIds) {
				return observeCall(() -> {
						GetVariantsByProductIdsRequest request = GetVariantsByProductIdsRequest.newBuilder()
										.addAllProductIds(productIds)
										.build();
						var rs = variantStub.getVariantsByProductIds(request);
						return rs.getVariantList().stream()
										.map(p -> ProductVariantResponse.builder()
														.id(p.getId())
														.productId(p.getProductId())
														.sku(p.getSku())
														.build())
										.toList();
				});
		}
}
