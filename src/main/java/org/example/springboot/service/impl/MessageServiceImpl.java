 package org.example.springboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.springboot.entity.Blog;
import org.example.springboot.entity.Message;
import org.example.springboot.mapper.BlogMapper;
import org.example.springboot.mapper.MessageMapper;
import org.example.springboot.service.IBlogService;
import org.example.springboot.service.IMessageService;
import org.springframework.stereotype.Service;

 /**
  * <p>
  *  服务实现类
  * </p>
  */
 @Service
 public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

 }
