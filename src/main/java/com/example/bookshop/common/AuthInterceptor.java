package com.example.bookshop.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenStore tokenStore;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuthInterceptor(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }

    //执行handler之前调用拦截方法(拦截规则写在config里
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        // 放行浏览器的预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("token");
        Integer userId = tokenStore.getUserId(token);

        if (userId == null) {
            response.setContentType("application/json;charset=UTF-8");
            //Map是Result的另一种写法(都有code,message,data
            Map<String, Object> body = new HashMap<>();
            body.put("code", 401);
            body.put("message", "未登录或登录已过期");
            body.put("data", null);
            response.getWriter().write(objectMapper.writeValueAsString(body));
            return false;   // 拦下，不进 Controller
        }

        // 校验通过：把 userId 挂到 request 上，Controller 直接取
        request.setAttribute("userId", userId);
        return true;
    }
}