package al.bruno.tig.web;

import al.bruno.tig.content.ContentProperties;
import al.bruno.tig.content.ContentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.ResourceUrlEncodingFilter;
import org.springframework.web.servlet.resource.VersionResourceResolver;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

@Configuration
class WebConfig implements WebMvcConfigurer {
    // Photos that are not saved yet come from Contentful's image server; the style attribute sets the category colour
    private static final String CONTENT_SECURITY_POLICY = String.join("; ",
            "default-src 'self'",
            "img-src 'self' https:",
            "style-src-attr 'unsafe-inline'",
            "object-src 'none'",
            "base-uri 'none'",
            "form-action 'self'",
            "frame-ancestors 'none'");

    private final ContentService contentService;
    private final ContentProperties properties;

    WebConfig(ContentService contentService, ContentProperties properties) {
        this.contentService = contentService;
        this.properties = properties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Before PageController, which accepts every address
        registry.setOrder(Ordered.HIGHEST_PRECEDENCE);
        // Templates link to these with a hash of the file in the name, so they can be cached for long
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic())
                .resourceChain(true)
                .addResolver(new VersionResourceResolver().addContentVersionStrategy("/**"));
        // Photos saved from Contentful; a changed photo gets a new address
        registry.addResourceHandler("/media/**")
                .addResourceLocations(folder(properties.photoDirectory()))
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic());
        // Photos that belong to a content.json
        registry.addResourceHandler("/photos/**")
                .addResourceLocations(folder(properties.location().resolve("photos")))
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic());
    }

    private static Resource folder(Path path) {
        // Spring recognises a folder by the slash at the end
        return new FileSystemResource(path.toAbsolutePath() + "/");
    }

    /** Puts the file hashes into the links that templates create with {@code @{...}}. */
    @Bean
    ResourceUrlEncodingFilter resourceUrlEncodingFilter() {
        return new ResourceUrlEncodingFilter();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                response.setHeader("Content-Security-Policy", CONTENT_SECURITY_POLICY);
                response.setHeader("X-Content-Type-Options", "nosniff");
                response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
                return true;
            }
        });
        // Without content, 503 tells search engines to come back instead of removing the pages
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws IOException {
                if (contentService.isAvailable()) {
                    return true;
                }
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                response.setHeader("Retry-After", "60");
                response.setContentType("text/html;charset=UTF-8");
                new ClassPathResource("unavailable.html").getInputStream().transferTo(response.getOutputStream());
                return false;
            }
        }).excludePathPatterns("/assets/**", "/actuator/**");
    }
}
