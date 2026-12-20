package com.example.bookshop.config;

import com.example.bookshop.common.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
//调用声明
    private final AuthInterceptor authInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    //添加拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //登记。add拦截器
        registry.addInterceptor(authInterceptor)
                //拦截路径带/api/的前端api请求
                .addPathPatterns("/api/**")
                // 免登录白名单
                .excludePathPatterns(
                        "/api/user/register",
                        "/api/user/login",
                        "/api/book/list",   // 图书列表游客可看
                        "/api/book/*"       // 图书详情 /api/book/1 游客可看
                );
    }
}
