package org.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.springboot.entity.Collect;
import org.example.springboot.entity.Follow;
import org.example.springboot.mapper.CollectMapper;
import org.example.springboot.mapper.FollowMapper;
import org.example.springboot.service.ICollectService;
import org.example.springboot.service.IFollowService;
import org.springframework.stereotype.Service;

@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements IFollowService {
}
