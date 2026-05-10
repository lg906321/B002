package com.shortlink.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {
    
    SUCCESS(200, "操作成功"),
    SYSTEM_ERROR(500, "系统异常"),
    PARAM_ERROR(400, "参数错误"),
    NOT_LOGIN(401, "未登录或登录已过期"),
    NO_PERMISSION(403, "没有权限"),
    NOT_FOUND(404, "资源不存在"),
    
    USER_NOT_EXIST(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    USERNAME_EXIST(1003, "用户名已存在"),
    
    SHORTLINK_NOT_EXIST(2001, "短链接不存在"),
    SHORTLINK_EXPIRED(2002, "短链接已过期"),
    SHORTLINK_CODE_EXIST(2003, "短链接码已存在");
    
    private final Integer code;
    private final String message;
}
