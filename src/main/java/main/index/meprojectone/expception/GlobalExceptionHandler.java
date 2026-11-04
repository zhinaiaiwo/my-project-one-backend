package main.index.meprojectone.expception;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import lombok.extern.slf4j.Slf4j;
import main.index.meprojectone.common.Result;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Token 过期：给前端明确提示，方便触发"重新登录" */
    @ExceptionHandler(TokenExpiredException.class)
    public Result handleTokenExpired(TokenExpiredException e) {
        e.printStackTrace();
        return Result.error("登录已过期，请重新登录");
    }

    /** 其他 JWT 异常：签名错误、格式错误、被篡改 */
    @ExceptionHandler(JWTVerificationException.class)
    public Result handleJwtException(JWTVerificationException e) {
        e.printStackTrace();
        return Result.error(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "Token 无效");
    }

    @ExceptionHandler
    public Result ExceptionHandler(Exception e) {
        e.printStackTrace();
        return Result.error(StringUtils.hasLength(e.getMessage()) ? e.getMessage() : "操作失败");
    }

    @ExceptionHandler(BizException.class)
    public Result handleBizException(BizException e) {
        // 业务异常是预期内的，只记 warn，不打堆栈
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler
    public Result handNoResourceFoundException(NoResourceFoundException e) {
        String s = e.getMessage().split("'")[1];
        log.error("{}不存在", s);
        return Result.error("路径" + s + "不存在");
    }

    @ExceptionHandler
    public Result isMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        String s = e.getMessage().split("'")[1];
        log.error("e = ", e);
        log.error("缺少参数：{}", s);
        return Result.error("缺少参数：" + s);
    }
}
