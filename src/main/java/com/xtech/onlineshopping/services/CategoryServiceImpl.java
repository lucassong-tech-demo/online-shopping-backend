package com.xtech.onlineshopping.services;

import com.xtech.onlineshopping.exceptions.APIException;
import com.xtech.onlineshopping.exceptions.ResourceNotFoundException;
import com.xtech.onlineshopping.model.Category;
import com.xtech.onlineshopping.payload.CategoryDTO;
import com.xtech.onlineshopping.payload.CategoryResponse;
import com.xtech.onlineshopping.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);

        List<Category> categories = categoryPage.getContent();
        List<CategoryDTO> categoryDTOS = categories.stream()
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .toList();

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setCategoryName(categoryDTO.getCategoryName());
        Category categoryFromDb = categoryRepository.findByCategoryName(category.getCategoryName());
        if (categoryFromDb != null)
            throw new APIException("Category with the name " + category.getCategoryName() + " already exists !!!");
        Category savedCategory;
        try {
            savedCategory = categoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            throw new APIException("Category with the name " + category.getCategoryName() + " already exists !!!");
        }
        return modelMapper.map(savedCategory, CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

        categoryRepository.delete(category);
        return modelMapper.map(category, CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId) {
        Category savedCategory = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","categoryId",categoryId));

        Category categoryWithSameName = categoryRepository.findByCategoryName(categoryDTO.getCategoryName());
        if (categoryWithSameName != null && !categoryWithSameName.getCategoryId().equals(categoryId))
            throw new APIException("Category with the name " + categoryDTO.getCategoryName() + " already exists !!!");

        savedCategory.setCategoryName(categoryDTO.getCategoryName());
        try {
            savedCategory = categoryRepository.saveAndFlush(savedCategory);
        } catch (DataIntegrityViolationException exception) {
            throw new APIException("Category with the name " + categoryDTO.getCategoryName() + " already exists !!!");
        }
        return modelMapper.map(savedCategory, CategoryDTO.class);
    }
}
