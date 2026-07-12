package com.cona.pos.mapper;

import com.cona.pos.dto.request.ProductRequest;
import com.cona.pos.dto.response.ProductResponse;
import com.cona.pos.entity.Product;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-12T21:02:58+0700",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.11 (Microsoft)"
)
@Component
public class ProductMapperImpl implements ProductMapper {

    @Override
    public Product toEntity(ProductRequest request) {
        if ( request == null ) {
            return null;
        }

        Product.ProductBuilder product = Product.builder();

        product.name( request.name() );
        product.price( request.price() );
        product.category( request.category() );
        product.image( request.image() );

        return product.build();
    }

    @Override
    public ProductResponse toResponse(Product product) {
        if ( product == null ) {
            return null;
        }

        String id = null;
        String name = null;
        long price = 0L;
        String category = null;
        String image = null;

        id = product.getId();
        name = product.getName();
        price = product.getPrice();
        category = product.getCategory();
        image = product.getImage();

        ProductResponse productResponse = new ProductResponse( id, name, price, category, image );

        return productResponse;
    }

    @Override
    public List<ProductResponse> toResponseList(List<Product> products) {
        if ( products == null ) {
            return null;
        }

        List<ProductResponse> list = new ArrayList<ProductResponse>( products.size() );
        for ( Product product : products ) {
            list.add( toResponse( product ) );
        }

        return list;
    }
}
