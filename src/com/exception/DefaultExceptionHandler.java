package com.exception;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.servlet.ModelAndView;

/**
 * 默认异常处理器，用于全局捕获和处理异常.
 */
@ControllerAdvice
public class DefaultExceptionHandler {

    /**
     * 处理未授权异常.
     *
     * @param request 原生Web请求对象
     * @param e 未授权异常对象
     * @return 包含异常信息的视图模型
     */
    @ExceptionHandler({UnauthorizedException.class}) // 指定处理的异常类型
    @ResponseStatus(HttpStatus.UNAUTHORIZED) // 设置响应状态码为401未授权
    public ModelAndView processUnauthenticatedException(NativeWebRequest request, UnauthorizedException e) {
        ModelAndView mv = new ModelAndView(); // 创建视图模型对象
        mv.addObject("ex", e); // 将异常对象添加到模型中
        mv.setViewName("unauthorized"); // 设置视图名称为"unauthorized"
        return mv; // 返回视图模型
    }
}
