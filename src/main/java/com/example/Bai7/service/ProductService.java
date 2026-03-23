package com.example.Bai7.service;

import com.example.Bai7.model.Product;
import com.example.Bai7.repository.CategoryRepository;
import com.example.Bai7.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Tìm kiếm + lọc + sắp xếp + phân trang
     *
     * @param keyword    từ khóa tìm theo tên (null hoặc "" = không lọc)
     * @param categoryId lọc theo category (null = tất cả)
     * @param sortBy     "price_asc" | "price_desc" | mặc định theo id
     * @param page       trang hiện tại (0-based)
     * @param size       số sản phẩm mỗi trang
     */
    public Page<Product> searchProducts(String keyword, Integer categoryId,
                                        String sortBy, int page, int size) {
        Sort sort;
        if ("price_asc".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "price");
        } else if ("price_desc".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "price");
        } else {
            sort = Sort.by(Sort.Direction.ASC, "id");
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        return productRepository.findByNameAndCategory(keyword, categoryId, pageable);
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}