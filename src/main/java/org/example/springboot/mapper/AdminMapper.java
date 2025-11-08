package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.springboot.entity.Admin;
import org.example.springboot.entity.User;

/**
 * <p>
 *  Mapper 接口
 * </p>
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {


}
