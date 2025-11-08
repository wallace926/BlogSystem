package org.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Blog;
import org.example.springboot.entity.Collect;
import org.example.springboot.entity.Follow;
import org.example.springboot.entity.User;
import org.example.springboot.service.IBlogService;
import org.example.springboot.service.ICollectService;
import org.example.springboot.service.IFollowService;
import org.example.springboot.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 前端控制器
 * </p>
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;
    @Resource
    private IFollowService followService;
    @Resource
    private ICollectService collectService;
    @Resource
    private IBlogService blogService;

    //新增或更新
    @PostMapping
    public Result save(@RequestBody User user) {
        return Result.success(userService.saveOrUpdate(user));
    }

    //删除
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(userService.removeById(id));
    }

    //批量删除
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(userService.removeByIds(ids));
    }

    //查询所有
    @GetMapping
    public Result findAll() {
        return Result.success(userService.list());
    }

    @GetMapping("/info/{id}")
    public Result info(@PathVariable Integer id) {
        //查询关注数
        LambdaQueryWrapper<Follow> wrapper1=new LambdaQueryWrapper<>();
        wrapper1.eq(Follow::getUserId,id);
        long followCount=followService.count(wrapper1);

        //查询粉丝量
        LambdaQueryWrapper<Follow> wrapper2=new LambdaQueryWrapper<>();
        wrapper2.eq(Follow::getItemId,id);
        long count2=followService.count(wrapper2);

        //查询收藏数
        LambdaQueryWrapper<Blog> blogWrapper=new LambdaQueryWrapper<>();
        blogWrapper.eq(Blog::getUserId,id);
        List<Blog> blogList = blogService.list(blogWrapper);

        List<Collect> collectList = collectService.list();
        int collectCount=0;
        for(Collect collect:collectList){
            for(Blog blog:blogList){
                if(Objects.equals(collect.getItemId(),blog.getId())){
                    collectCount++;
                }
            }
        }

        JSONObject jsonObject=new JSONObject();
        jsonObject.set("followCount",followCount);
        jsonObject.set("count2",count2);
        jsonObject.set("collectCount",collectCount);
        return Result.success(jsonObject);
    }

    //查询ById
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

    //分页查询
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(User::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(User::getNickname, keyword);
        }

        return Result.success(userService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}

