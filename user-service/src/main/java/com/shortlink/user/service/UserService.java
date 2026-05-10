package com.shortlink.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shortlink.user.dto.LoginDTO;
import com.shortlink.user.dto.RegisterDTO;
import com.shortlink.user.entity.User;
import com.shortlink.user.vo.LoginVO;

public interface UserService extends IService<User> {
    
    LoginVO login(LoginDTO dto);
    
    void register(RegisterDTO dto);
    
    User getByUsername(String username);
}
