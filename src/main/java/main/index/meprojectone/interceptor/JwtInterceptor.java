package main.index.meprojectone.interceptor;

import com.alibaba.fastjson2.JSON;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Utils.JwtUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.common.UserContext;
import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.List;

/**
 * 登录拦截器：校验 Authorization 头中的 accessToken，并把当前用户写入 {@link UserContext}。
 * 登录、注册、验证码、Swagger、上传文件等公开路径放行。
 */
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private static final List<String> PUBLIC_PREFIXES = List.of(
            "/user/login",
            "/user/register",
            "/user/refresh",
            "/code/",
            "/v3/api-docs",
            "/swagger-ui",
            "/swagger-ui.html",
            "/uploads/",
            "/error",
            "/favicon.ico"
    );

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (isPublic(path)) {
            return true;
        }

        JwtUtil.Payload payload;
        try {
            String token = JwtUtil.resolveToken(request.getHeader("Authorization"));
            payload = jwtUtil.parseAccessToken(token);
        } catch (TokenExpiredException e) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        } catch (JWTVerificationException | IllegalArgumentException e) {
            writeError(response, 401, "登录状态无效，请重新登录");
            return false;
        } catch (BizException e) {
            writeError(response, 401, "登录状态无效，请重新登录");
            return false;
        }

        UserContext.set(payload.userId(), payload.role());

        // 管理端接口的角色校验
        if (handler instanceof HandlerMethod handlerMethod) {
            boolean adminOnly = handlerMethod.hasMethodAnnotation(RequireAdmin.class)
                    || handlerMethod.getBeanType().isAnnotationPresent(RequireAdmin.class);
            if (adminOnly && payload.role() != UserType.ADMIN) {
                writeError(response, 403, "该操作需要健康管理员权限");
                return false;
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isPublic(String path) {
        return PUBLIC_PREFIXES.stream().anyMatch(path::startsWith);
    }

    private void writeError(HttpServletResponse response, int code, String msg) throws IOException {
        UserContext.clear();
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(code);
        response.getWriter().write(JSON.toJSONString(Result.error(code, msg)));
    }
}
