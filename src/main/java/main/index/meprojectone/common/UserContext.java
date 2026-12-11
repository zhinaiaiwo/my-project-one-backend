package main.index.meprojectone.common;

import main.index.meprojectone.enums.UserType;
import main.index.meprojectone.expception.BizException;

/**
 * 当前请求的登录用户上下文，由 JwtInterceptor 写入、afterCompletion 清理。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Long userId, UserType role) {
        HOLDER.set(new LoginUser(userId, role == null ? UserType.USER : role));
    }

    public static LoginUser get() {
        LoginUser loginUser = HOLDER.get();
        if (loginUser == null) {
            throw new BizException("请先登录");
        }
        return loginUser;
    }

    public static Long getUserId() {
        return get().userId();
    }

    public static UserType getRole() {
        return get().role();
    }

    public static boolean isAdmin() {
        LoginUser loginUser = HOLDER.get();
        return loginUser != null && loginUser.role() == UserType.ADMIN;
    }

    public static void clear() {
        HOLDER.remove();
    }

    public record LoginUser(Long userId, UserType role) {
    }
}
