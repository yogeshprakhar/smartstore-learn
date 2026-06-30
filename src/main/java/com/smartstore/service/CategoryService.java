package com.smartstore.service;

import com.smartstore.config.CacheConfig;
import com.smartstore.dto.request.CategoryRequest;
import com.smartstore.dto.response.CategoryResponse;
import com.smartstore.entity.Category;
import com.smartstore.exception.BusinessException;
import com.smartstore.exception.ResourceAlreadyExistsException;
import com.smartstore.exception.ResourceNotFoundException;
import com.smartstore.mapper.CategoryMapper;
import com.smartstore.repository.CategoryRepository;
import com.smartstore.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Cacheable(value = CacheConfig.CACHE_CATEGORIES, key = "'all'")
    public List<CategoryResponse> getAllCategories() {
        return categoryMapper.toResponseList(
                categoryRepository.findAllTopLevelWithSubCategories()
        );
    }

    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        return categoryMapper.toResponse(category);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_CATEGORIES, allEntries = true)
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceAlreadyExistsException(
                    "Category already exists: " + request.getName());
        }

        Category parent = null;
        if (request.getParentId() != null) {
            parent = categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category", request.getParentId()));
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .parent(parent)
                .build();

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.CACHE_CATEGORIES, allEntries = true)
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        if (productRepository.existsByCategoryId(id)) {
            throw new BusinessException(
                    "Cannot delete category with existing products. Reassign products first.");
        }

        categoryRepository.delete(category);
        log.info("Category deleted: id={}", id);
    }
}
