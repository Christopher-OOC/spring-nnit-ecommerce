package com.example.demo2.controller;

import com.example.demo2.model.Cart;
import com.example.demo2.model.CartItem;
import com.example.demo2.model.Product;
import com.example.demo2.repository.CartItemRepository;
import com.example.demo2.repository.CartRepository;
import com.example.demo2.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class CustomerController {

    Cart cart = new Cart();

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired

    private ProductRepository productRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CartRepository cartRepository;

    @GetMapping(value = "/shop")
    public String goShopping(Model model) {
        List<Product> products = productRepository.findAll();

        model.addAttribute("cart", cart);
        model.addAttribute("products", products);

        return "shop";
    }

    @GetMapping(value = "/product-view/{id}")
    public String productView(@PathVariable("id") int id, Model model) {
        Product product = productRepository.findById(id).get();

        model.addAttribute("product", product);

        return "product-view";
    }

    @GetMapping(value = "/add-to-cart/{id}")
    public String addToCart(@PathVariable("id") int id,
                            Model model,
                            RedirectAttributes redirectAttributes
    ) {
        Product product = productRepository.findById(id).get();


        cart = cartRepository.save(cart);

        CartItem oldCartItem = null;
        for (CartItem ci : cart.getCartItems()) {
            if (ci.getProduct().getId() == id) {
                oldCartItem = ci;
                break;
            }
        }

        if (oldCartItem == null) {
            CartItem newCartItem = new CartItem();
            newCartItem.setProduct(product);
            newCartItem.setQuantity(1);
            newCartItem.setCart(cart);

            cart.getCartItems().add(newCartItem);
        }
        else {
            oldCartItem.setQuantity(oldCartItem.getQuantity() + 1);
        }

        cart = cartRepository.save(cart);

        redirectAttributes.addFlashAttribute("message", "Your item has been added successfully!");

        return "redirect:/cart";
    }

    @GetMapping(value = "/cart")
    public String showCart(Model model) {

        model.addAttribute("cart", cart);

        return "cart";
    }

    @GetMapping(value = "/update-cart-item/{id}")
    public String updateCartItem(
            @RequestParam(name = "newQuantity", required = false) Integer newQuantity,
            @PathVariable("id") int id) {

        for (CartItem i : cart.getCartItems()) {
            if (i.getId() == id) {
                i.setQuantity(newQuantity);
                break;
            }
        }

        cart = cartRepository.save(cart);

        return "redirect:/cart";
    }

}

