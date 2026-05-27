package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.entity.Product;
import com.warehouse.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    public Page<Product> listProducts(int page, int size, String keyword, String category) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Product::getSkuName, keyword)
                    .or().like(Product::getSkuCode, keyword)
                    .or().like(Product::getBarcode, keyword));
        }
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Product::getCategory, category);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Product> listAll() {
        return productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1));
    }

    public Product getById(Long id) {
        return productMapper.selectById(id);
    }

    public Product getByBarcode(String barcode) {
        return productMapper.selectOne(
                new LambdaQueryWrapper<Product>().eq(Product::getBarcode, barcode));
    }

    public Product create(Product product) {
        Product existing = productMapper.selectOne(
                new LambdaQueryWrapper<Product>().eq(Product::getSkuCode, product.getSkuCode()));
        if (existing != null) {
            throw new BusinessException("商品编码已存在");
        }
        product.setStatus(1);
        productMapper.insert(product);
        return product;
    }

    public Product update(Product product) {
        productMapper.updateById(product);
        return product;
    }

    public void delete(Long id) {
        productMapper.deleteById(id);
    }
}
