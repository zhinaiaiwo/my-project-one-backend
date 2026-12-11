package main.index.meprojectone.common;

import main.index.meprojectone.expception.BizException;

/**
 * 简单的接口权限断言。
 */
public final class AuthChecks {

    private AuthChecks() {
    }

    /** 只允许操作自己的数据。 */
    public static void requireSelf(Long userId) {
        if (userId == null || !userId.equals(UserContext.getUserId())) {
            throw new BizException("无权操作其他用户的数据");
        }
    }

    /** 只允许健康管理员调用。 */
    public static void requireAdmin() {
        if (!UserContext.isAdmin()) {
            throw new BizException("该操作需要健康管理员权限");
        }
    }

    /** 只允许普通用户调用。 */
    public static void requireUser() {
        if (UserContext.isAdmin()) {
            throw new BizException("该操作仅普通用户可用");
        }
    }
}
