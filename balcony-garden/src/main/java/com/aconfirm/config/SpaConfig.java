package com.aconfirm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * <h2>SPA 前端路由回退配置</h2>
 *
 * <p>Vue Router 使用 HTML5 History 模式（createWebHistory），
 * 当用户直接访问 /plants、/reminders 等路由时，
 * 服务端需要返回 index.html 而不是 404。</p>
 *
 * <p>原理：所有找不到静态资源的非 API 请求，统一回退到 index.html，
 * 由 Vue Router 接管前端路由。</p>
 *
 * @author Avioleter
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath,
                                                   Resource location) throws IOException {
                        Resource requestedResource = location.createRelative(resourcePath);
                        // 静态文件（JS/CSS/图片等）存在则直接返回
                        if (requestedResource.exists() && requestedResource.isReadable()) {
                            return requestedResource;
                        }
                        // API 路径不拦截，交给 Controller 处理
                        if (resourcePath.startsWith("api/") || resourcePath.equals("api")) {
                            return null;
                        }
                        // 其余路径回退到 index.html（SPA 前端路由）
                        return location.createRelative("index.html");
                    }
                });
    }
}
