package com.aftersales.servlet;

import com.aftersales.common.ServiceException;
import com.aftersales.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ExceptionFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(ExceptionFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        try {
            chain.doFilter(request, response);
        } catch (ServiceException e) {
            log.warn("业务异常 [{}]: {}", e.getCode(), e.getMessage());
            if (!resp.isCommitted()) {
                ResponseUtil.error(resp, e.getCode(), e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            log.warn("参数错误: {}", e.getMessage());
            if (!resp.isCommitted()) {
                ResponseUtil.error(resp, 400, e.getMessage());
            }
        } catch (Exception e) {
            log.error("系统异常", e);
            if (!resp.isCommitted()) {
                ResponseUtil.error(resp, 500, "服务器内部错误");
            }
        }
    }
}