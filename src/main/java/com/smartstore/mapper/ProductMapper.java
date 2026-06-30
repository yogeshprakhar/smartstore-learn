package com.smartstore.mapper;

import com.smartstore.dto.response.CategoryResponse;
import com.smartstore.dto.response.ProductResponse;
import com.smartstore.entity.Category;
import com.smartstore.entity.Product;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct generates the implementation at compile-time.
 * The generated class is a Spring bean (componentModel = "spring"),
 * so you can @Autowired / inject it anywhere.
 */
@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface ProductMapper {

    @Mapping(source = "category", target = "category")  // this is useless try to comment it and test it
    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponseList(List<Product> products);

    @Mapping(source = "parent.id", target = "parentId")
    CategoryResponse toCategoryResponse(Category category);
}
