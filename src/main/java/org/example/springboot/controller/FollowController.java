package org.example.springboot.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Follow;
import org.example.springboot.entity.Follow;
import org.example.springboot.service.IFollowService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/follow")
public class FollowController {
    @Resource
    private IFollowService followService;

    //新增或更新
    @PostMapping
    public Result save(@RequestBody Follow follow) {
        Account account=TokenUtils.getCurrentUser();
        //不能关注自己
        if(Objects.equals(account.getId(),follow.getItemId())){
            return Result.error("605","不能关注自己");
        }
        follow.setUserId(account.getId());

        try{
            followService.saveOrUpdate(follow);
        }catch (Exception e){
            LambdaQueryWrapper<Follow> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Follow::getUserId,account.getId());
            wrapper.eq(Follow::getItemId,follow.getItemId());
            followService.remove(wrapper);
            return Result.error("605","取消关注");
        }

        return Result.success();
    }

    //删除
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(followService.removeById(id));
    }

    //批量删除
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(followService.removeByIds(ids));
    }

    //查询所有
    @GetMapping
    public Result findAll() {
        return Result.success(followService.list());
    }

    //查询ById
    @GetMapping("/checkFollow/{id}")
    public Result checkFollow(@PathVariable Integer id) {
        LambdaQueryWrapper<Follow>wrapper=new LambdaQueryWrapper<Follow>();
        wrapper.eq(Follow::getUserId,TokenUtils.getCurrentUser().getId());
        wrapper.eq(Follow::getItemId,id);

        return followService.count(wrapper)>0? Result.success() : Result.error("605","未关注");
    }

    //查询ById
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(followService.getById(id));
    }


    //分页查询
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Follow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Follow::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Follow::getUserId, keyword);
        }

        return Result.success(followService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}
