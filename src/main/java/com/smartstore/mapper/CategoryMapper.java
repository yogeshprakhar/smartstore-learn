package com.smartstore.mapper;

import com.smartstore.dto.response.CategoryResponse;
import com.smartstore.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * ============================================================
 *  MAPSTRUCT MAPPERS
 * ============================================================
 *
 *  MapStruct generates the implementation at compile time
 *  (no reflection = blazing fast, no runtime overhead).
 *
 *  @Mapper(componentModel = "spring")
 *    → generated impl is a Spring @Component (injectable)
 *
 *  @Mapping(source = "x", target = "y")
 *    → when field names differ between entity and DTO
 *
 *  @Mapping(target = "field", ignore = true)
 *    → skip field during mapping
 *
 *  @AfterMapping / @BeforeMapping
 *    → hook into the mapping lifecycle for custom logic
 */

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(source = "parent.id", target = "parentId")
    CategoryResponse toResponse(Category category);

    List<CategoryResponse> toResponseList(List<Category> categories);
}
