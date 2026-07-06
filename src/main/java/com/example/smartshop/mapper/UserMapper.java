package com.example.smartshop.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT password FROM t_user WHERE username = #{username}")
    String findPasswordByUsername(String username);

    @Select("SELECT r.role FROM t_role r " +
            "JOIN t_user_role ur ON r.id = ur.role_id " +
            "JOIN t_user u ON u.id = ur.user_id " +
            "WHERE u.username = #{username}")
    List<String> findRolesByUsername(String username);
}