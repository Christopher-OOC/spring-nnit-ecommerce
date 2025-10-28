package com.example.demo2.controller;

import com.example.demo2.model.Product;
import com.example.demo2.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;

@Controller
public class AdminController {

    @Autowired
    private ProductRepository productRepository;

    @GetMapping(value = "/")
    public String showIndexPage() {
        return "index";
    }

    @GetMapping(value = "/add-product")
    public String showAddProductPage() {

        return "add-product";
    }

    @PostMapping(value = "/add-product")
    public String submitProduct(@ModelAttribute Product product,
                                @RequestParam("file") MultipartFile file) throws IOException {
        byte[] imageContent = file.getBytes();
        String imageBase64 = Base64.getEncoder().encodeToString(imageContent);
        String imageString = "data:image/png;base64," + imageBase64;

        product.setImage(imageString);

        productRepository.save(product);

        return "redirect:/list-products";
    }

    @GetMapping(value = "/list-products")
    public String showProducts(Model model) {
        List<Product> products = productRepository.findAll();

        if (products.isEmpty()) {
            model.addAttribute("message", "No product created yet!");
        }
        else {
            model.addAttribute("products", products);
        }

        return "list-products";
    }

    @GetMapping(value = "/edit-product/{id}")
    public String showEditPage(@PathVariable("id") int id, Model model) {
        Product product  = productRepository.findById(id).get();

        model.addAttribute("product", product);

        return "edit-product";
    }

    @PostMapping(value = "/edit-product/{id}")
    public String editProduct(@PathVariable("id") int id, @ModelAttribute Product product) {
        product.setId(id);

        Product oldProduct = productRepository.findById(id).get();
        if (oldProduct.getImage() != null) {
            product.setImage(oldProduct.getImage());
        }

        productRepository.save(product);

        return "redirect:/list-products";
    }

    @GetMapping(value = "/delete-product/{id}")
    public String deleteProduct(@PathVariable("id") int id, Model model) {
       productRepository.deleteById(id);

        return "redirect:/list-products";
    }
}
