package main.index.meprojectone.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import main.index.meprojectone.Utils.jwtUtil;
import main.index.meprojectone.common.Result;
import main.index.meprojectone.expception.BizException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

//    @Autowired
    private jwtUtil jwtUtil;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        return HandlerInterceptor.super.preHandle(request, response, handler);
    }


    public void writeError(HttpServletResponse response, int code, String msg) throws IOException {
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(code);
        response.getWriter().write(JSON.toJSONString(Result.error(code, msg)));
//        response.getWriter().write(msg);
//        response.getWriter().flush();
//        response.getWriter().close();
    }

//    writeError
}
