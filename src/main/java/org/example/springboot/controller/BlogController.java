package org.example.springboot.controller;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Blog;
import org.example.springboot.entity.Collect;
import org.example.springboot.entity.Type;
import org.example.springboot.service.IBlogService;
import org.example.springboot.service.ICollectService;
import org.example.springboot.service.ITypeService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/blog")
public class BlogController {

    @Resource
    private IBlogService blogService;
    @Resource
    private ICollectService collectService;
    @Resource
    private ITypeService typeService;

    @GetMapping("/count")
    public Result count() {
        List<Type> typeList=typeService.list();
        List<Blog> blogList=blogService.list();
        JSONArray array=new JSONArray();
        for(Type type : typeList){
            int count=0;
            for(Blog blog:blogList){
                if(Objects.equals(type.getId(),blog.getTypeId())){
                    count++;
                }
            }
            JSONObject object=new JSONObject();
            object.set("name",type.getName());
            object.set("value",count);
            array.add(object);
        }
        return Result.success(array);
    }
    //新增或更新
    @PostMapping
    public Result save(@RequestBody Blog blog) {
        if (blog.getId() == null) {
            blog.setUserId(TokenUtils.getCurrentUser().getId());
            blog.setTime(DateUtil.now ());
        }
        return Result.success(blogService.saveOrUpdate(blog));
    }

    //删除
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(blogService.removeById(id));
    }

    //批量删除
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(blogService.removeByIds(ids));
    }

    //查询所有
    @GetMapping
    public Result findAll() {
        LambdaQueryWrapper<Blog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blog::getUserId, TokenUtils.getCurrentUser().getId());
        return Result.success(blogService.list(wrapper));
    }

    //查询ById
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(blogService.getById(id));
    }

    @GetMapping("/user/page")
    public Result findUserPage(@RequestParam Integer pageNum,
                                @RequestParam Integer pageSize,
                                @RequestParam Integer userId,
                                @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        queryWrapper.eq(Blog::getUserId, userId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        List<Collect>collectList=collectService.list();
        Account account= TokenUtils.getCurrentUser();

        Page<Blog> page = blogService.page(new Page<>(pageNum, pageSize), queryWrapper);
        page.getRecords().forEach(blog -> {
            int count=0;
            for(Collect collect : collectList){
                //判断是否被人收藏
                if(Objects.equals(collect.getItemId(),blog.getId())){
                    count++;//收藏数
                    //判断是否是自己收藏
                    if(Objects.equals(collect.getUserId(),account.getId())){
                        blog.setIsCollected(true);
                    }
                }
            }
            blog.setCount(count);
        });
        return Result.success(page);
    }

    @GetMapping("/collect/page")
    public Result findCollectPage(@RequestParam Integer pageNum,
                               @RequestParam Integer pageSize,
                               @RequestParam Integer userId,
                               @RequestParam(defaultValue = "") String keyword) {
        LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collect::getUserId,userId);
        //获取收藏博客的对象
        List<Collect>list=collectService.list(wrapper);
        if(CollectionUtil.isEmpty(list))return Result.success(collectService.page(new Page<>(pageNum, pageSize),wrapper));

        //获取收藏的博客
        List<Integer>ids=new ArrayList<>();
        for(Collect collect : list){
            ids.add(collect.getItemId());
        }

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        queryWrapper.in(Blog::getId,ids);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        List<Collect>collectList=collectService.list();
        Account account= TokenUtils.getCurrentUser();

        Page<Blog> page = blogService.page(new Page<>(pageNum, pageSize), queryWrapper);
        page.getRecords().forEach(blog -> {
            int count=0;
            for(Collect collect : collectList){
                //判断是否被人收藏
                if(Objects.equals(collect.getItemId(),blog.getId())){
                    count++;//收藏数
                    //判断是否是自己收藏
                    if(Objects.equals(collect.getUserId(),account.getId())){
                        blog.setIsCollected(true);
                    }
                }
            }
            blog.setCount(count);
        });
        return Result.success(page);
    }

    @GetMapping("/front/page")
    public Result findFrontPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam Integer typeId,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        if(typeId!=0){
            queryWrapper.eq(Blog::getTypeId,typeId);
        }

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        List<Collect>collectList=collectService.list();
        Account account= TokenUtils.getCurrentUser();

        Page<Blog> page = blogService.page(new Page<>(pageNum, pageSize), queryWrapper);
        page.getRecords().forEach(blog -> {
            int count=0;
            for(Collect collect : collectList){
                //判断是否被人收藏
                if(Objects.equals(collect.getItemId(),blog.getId())){
                    count++;//收藏数
                    //判断是否是自己收藏
                    if(Objects.equals(collect.getUserId(),account.getId())){
                        blog.setIsCollected(true);
                    }
                }
            }
            blog.setCount(count);
        });
        return Result.success(page);
    }

    //分页查询
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Blog::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Blog::getName, keyword);
        }

        return Result.success(blogService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}

