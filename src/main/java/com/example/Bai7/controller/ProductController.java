package com.example.Bai7.controller;

import com.example.Bai7.model.CartItem;
import com.example.Bai7.model.Product;
import com.example.Bai7.service.CategoryService;
import com.example.Bai7.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";
    private static final int PAGE_SIZE = 5;

    // ───────────────────────────── DANH SÁCH + TÌM KIẾM + LỌC + SẮP XẾP ─────────────────────────────

    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(defaultValue = "id_asc") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Product> productPage = productService.searchProducts(keyword, categoryId, sortBy, page, PAGE_SIZE);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("content", "product/list :: content");
        return "layout";
    }

    // ───────────────────────────── THÊM SẢN PHẨM ─────────────────────────────

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("content", "product/add :: content");
        return "layout";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("imageFile") MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);
            Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);
            product.setImage("/uploads/" + fileName);
        } else if (product.getId() != null) {
            Product existing = productService.getProductById(product.getId());
            if (existing != null) product.setImage(existing.getImage());
        }
        productService.saveProduct(product);
        return "redirect:/products";
    }

    // ───────────────────────────── SỬA SẢN PHẨM ─────────────────────────────

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        if (product == null) return "redirect:/products";
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("content", "product/edit :: content");
        return "layout";
    }

    // ───────────────────────────── XÓA SẢN PHẨM ─────────────────────────────

    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    // ───────────────────────────── GIỎ HÀNG ─────────────────────────────

    @SuppressWarnings("unchecked")
    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {
        Product product = productService.getProductById(id);
        if (product == null) return "redirect:/products";

        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null) cart = new HashMap<>();

        if (cart.containsKey(id)) {
            cart.get(id).setQuantity(cart.get(id).getQuantity() + quantity);
        } else {
            cart.put(id, new CartItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    quantity,
                    product.getImage()
            ));
        }
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }
}