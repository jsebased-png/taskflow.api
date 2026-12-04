package com.taskflow.api.Services;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Value("${taskflow.max-categories:50}")
    private int maxCategories;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(CategoryResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
        return CategoryResponseDTO.fromEntity(category);
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO requestDTO) {
        String normalizedName = requestDTO.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Ya existe una categoría registrada con el nombre: " + normalizedName);
        }
        if (categoryRepository.count() >= maxCategories) {
            throw new IllegalStateException("Se ha alcanzado el límite de categorías en el sistema.");
        }
        Category category = new Category(normalizedName, requestDTO.description());
        Category saved = categoryRepository.save(category);
        return CategoryResponseDTO.fromEntity(saved);
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoría no encontrada con ID: " + id);
        }
        categoryRepository.deleteById(id);
    }
}
