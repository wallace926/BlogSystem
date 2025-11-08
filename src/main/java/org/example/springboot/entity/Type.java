package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


/**
 * <p>
 * 实体类
 * </p>
 */
@Data
@TableName(value = "type")
public class Type {

    @TableId(value = "id", type = IdType.AUTO)// 设置主键自增
    private Integer id;

    private String name;

    private String info;

}

