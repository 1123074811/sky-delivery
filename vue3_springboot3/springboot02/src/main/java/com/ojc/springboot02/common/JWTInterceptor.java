package com.ojc.springboot02.common;

import cn.hutool.core.util.StrUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.ojc.springboot02.entity.Account;
import com.ojc.springboot02.entity.Admin;
import com.ojc.springboot02.exception.CustomerException;
import com.ojc.springboot02.service.AdminService;
import com.ojc.springboot02.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JWTInterceptor implements HandlerInterceptor {

    @Resource
    AdminService adminService;
    @Resource
    UserService userService;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //从请求头拿到token
        String token = request.getHeader("token");
        if (StrUtil.isEmpty(token)){
            //如果没拿到，从参数里再拿一次
            token = request.getParameter("token");
        }
        if (StrUtil.isBlank(token)){
            throw new CustomerException("401","您无权操作");
        }

        Account account = null;
        try {
            //拿到token的载荷数据
            String audience = JWT.decode(token).getAudience().get(0);
            String[] split = audience.split("-");
            String userId = split[0];
            String role = split[1];

            //根据token解析出来的userId和role，查询用户
            if ("ADMIN".equals(role)){
                account = adminService.selectById(userId);
            } else if ("USER".equals(role)) {
                account = userService.selectById(userId);
            }
            if (account == null){
                throw new CustomerException("401","您无权操作");
            }
        } catch (Exception e) {
            throw new CustomerException("401","您无权操作");
        }
        try {
            //验证签名
            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
            jwtVerifier.verify(token);
        } catch (Exception e) {
            throw new CustomerException("401","您无权操作");
        }
        return true;
    }
}
