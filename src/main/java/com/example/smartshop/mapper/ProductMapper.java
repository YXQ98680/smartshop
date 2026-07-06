package com.example.smartshop.mapper;

import com.example.smartshop.entity.Product;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("SELECT p.*, c.name as catName FROM product p LEFT JOIN category c ON p.cat_id = c.id " +
            "WHERE (1=1) " +
            "AND (#{name} IS NULL OR p.name LIKE concat('%', #{name}, '%')) " +
            "AND (#{catId} IS NULL OR p.cat_id = #{catId}) " +
            "AND (#{minPrice} IS NULL OR p.price >= #{minPrice}) " +
            "AND (#{maxPrice} IS NULL OR p.price <= #{maxPrice})")
    List<Product> search(@Param("name") String name,
                         @Param("catId") Integer catId,
                         @Param("minPrice") Double minPrice,
                         @Param("maxPrice") Double maxPrice);

    @Insert("INSERT INTO product(name, price, cat_id, descp, release_date, photo_url) " +
            "VALUES(#{name}, #{price}, #{catId}, #{descp}, #{releaseDate}, #{photoUrl})")
    void insert(Product product);

    @Delete("DELETE FROM product WHERE id = #{id}")
    void deleteById(Integer id);

    @Select("SELECT p.*, c.name as catName FROM product p LEFT JOIN category c ON p.cat_id = c.id WHERE p.id = #{id}")
    Product findById(Integer id);
}