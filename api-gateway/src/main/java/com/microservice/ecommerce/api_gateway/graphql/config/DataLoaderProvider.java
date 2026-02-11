package com.microservice.ecommerce.api_gateway.graphql.config;

import com.microservice.ecommerce.api_gateway.graphql.dataloader.DataLoaderKeys;
import com.microservice.ecommerce.api_gateway.graphql.dataloader.ProductImageDataLoader;
import com.microservice.ecommerce.api_gateway.graphql.dataloader.ProductVariantDataLoader;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoaderFactory;
import org.dataloader.DataLoaderRegistry;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoaderProvider {
		private final ProductImageDataLoader imageLoader;
		private final ProductVariantDataLoader variantLoader;

		public DataLoaderRegistry createRegistry() {
				DataLoaderRegistry registry = new DataLoaderRegistry();
				registry.register(DataLoaderKeys.PRODUCT_IMAGES, DataLoaderFactory.newMappedDataLoader(imageLoader));
				registry.register(DataLoaderKeys.PRODUCT_VARIANTS, DataLoaderFactory.newMappedDataLoader(variantLoader));
				return registry;
		}
}
