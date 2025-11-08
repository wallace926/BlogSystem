package org.example.springboot.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Blog;
import org.example.springboot.entity.Collect;
import org.example.springboot.entity.Message;
import org.example.springboot.service.IBlogService;
import org.example.springboot.service.ICollectService;
import org.example.springboot.service.IMessageService;
import org.example.springboot.utils.TokenUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/collect")
public class CollectController {
    @Resource
    private ICollectService collectService;
    @Resource
    private IMessageService messageService;
    @Resource
    private IBlogService blogService;

    //新增或更新
    @PostMapping
    public Result save(@RequestBody Collect collect) {
        Account account=TokenUtils.getCurrentUser();

        collect.setUserId(account.getId());

        try{
            collectService.saveOrUpdate(collect);
            Message message = new Message();
            message.setText("收藏了您的博客");
            message.setType("收藏");
            message.setTime(DateUtil.now());
            message.setFromUserId(account.getId());
            message.setItemId(collect.getItemId());
            Blog blog=blogService.getById(collect.getItemId());
            message.setToUserId(blog.getUserId());
            messageService.save(message);
        }catch (Exception e){
            LambdaQueryWrapper<Collect> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Collect::getUserId,account.getId());
            wrapper.eq(Collect::getItemId,collect.getItemId());
            collectService.remove(wrapper);
            return Result.error("605","取消收藏");
        }

        return Result.success();
    }

    //删除
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(collectService.removeById(id));
    }

    //批量删除
    @PostMapping("/del/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        return Result.success(collectService.removeByIds(ids));
    }

    //查询所有
    @GetMapping
    public Result findAll() {
        return Result.success(collectService.list());
    }

    //查询ById
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(collectService.getById(id));
    }


    //分页查询
    @GetMapping("/page")
    public Result findPage(@RequestParam Integer pageNum,
                           @RequestParam Integer pageSize,
                           @RequestParam(defaultValue = "") String keyword) {

        LambdaQueryWrapper<Collect> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Collect::getId);

        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.like(Collect::getUserId, keyword);
        }

        return Result.success(collectService.page(new Page<>(pageNum, pageSize), queryWrapper));
    }
}
