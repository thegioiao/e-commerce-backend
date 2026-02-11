package com.microservice.ecommerce.api_gateway.graphql.resolver;

import com.microservice.ecommerce.api_gateway.dto.product.response.ProductImageResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductResponse;
import com.microservice.ecommerce.api_gateway.dto.product.response.ProductVariantResponse;
import com.microservice.ecommerce.api_gateway.graphql.dataloader.DataLoaderKeys;
import graphql.schema.DataFetchingEnvironment;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
@Slf4j
public class ProductResolver {

		@SchemaMapping(typeName = "Product", field = "images")
		public CompletableFuture<List<ProductImageResponse>> images(ProductResponse product, DataFetchingEnvironment env) {
				log.info(">>>> RESOLVER images productId={}", product.getId());
				DataLoader<Long, List<ProductImageResponse>> loader = env.getDataLoader(DataLoaderKeys.PRODUCT_IMAGES);
				return loader.load(product.getId());
		}

		@SchemaMapping(typeName = "Product", field = "variants")
		public CompletableFuture<List<ProductVariantResponse>> variants(
						ProductResponse product, DataFetchingEnvironment env) {
				log.info(">>>> RESOLVER variants productId={}", product.getId());
				DataLoader<Long, List<ProductVariantResponse>> loader = env.getDataLoader(DataLoaderKeys.PRODUCT_VARIANTS);
				return loader.load(product.getId());
		}
}
