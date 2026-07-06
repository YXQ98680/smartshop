package com.example.smartshop.controller;

import com.example.smartshop.entity.Product;
import com.example.smartshop.mapper.ProductMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Controller
public class ProductController {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/product/list")
    public String list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer catId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "1") Integer pageNum,
            Model model) {

        String cacheKey = "product_list_" + pageNum + "_" + name + "_" + catId + "_" + minPrice + "_" + maxPrice;
        List<Product> products = (List<Product>) redisTemplate.opsForValue().get(cacheKey);

        if (products == null) {
            System.out.println("=== Redis 未命中，查询 MySQL ===");
            PageHelper.startPage(pageNum, 5);
            products = productMapper.search(name, catId, minPrice, maxPrice);
            PageInfo<Product> pageInfo = new PageInfo<>(products);
            redisTemplate.opsForValue().set(cacheKey, products, 10, TimeUnit.SECONDS);
            model.addAttribute("pageInfo", pageInfo);
        } else {
            System.out.println("=== 命中 Redis 缓存！ ===");
            PageInfo<Product> pageInfo = new PageInfo<>(products);
            model.addAttribute("pageInfo", pageInfo);
        }

        model.addAttribute("name", name);
        model.addAttribute("catId", catId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "product_list";
    }

    @GetMapping("/product/add")
    public String addPage() {
        return "add_product";
    }

    @PostMapping("/product/add")
    public String addProduct(Product product) {
        product.setReleaseDate(new Date());
        product.setPhotoUrl("img/p1.jpg");
        productMapper.insert(product);
        redisTemplate.delete("product_list_*");
        return "redirect:/product/list";
    }

    @GetMapping("/product/delete")
    public String delete(@RequestParam Integer id) {
        productMapper.deleteById(id);
        redisTemplate.delete("product_list_*");
        return "redirect:/product/list";
    }

    @GetMapping("/product/detail")
    @ResponseBody
    @Cacheable(value = "product", key = "#id")
    public Product detail(@RequestParam Integer id) {
        System.out.println("=== 未命中声明式缓存，执行数据库查询 ===");
        return productMapper.findById(id);
    }
}