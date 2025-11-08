package org.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.User;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 */
public interface IUserService extends IService<User> {


    List<User> getUserList();

    Account login(Account account);

    void register(Account account);

    void updatePassword(Account account);
}
