package com.lzs.mall.common.interceptor;

import cn.hutool.core.lang.UUID;
import com.lzs.mall.common.constant.CommonConstants;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Order(1)
@Component
public class TraceIdFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String traceId = UUID.fastUUID().toString(true);
        MDC.put(CommonConstants.TRACE_ID, traceId);
        try {
            if (res instanceof HttpServletResponse) {
                ((HttpServletResponse) res).setHeader("X-Trace-Id", traceId);
            }
            chain.doFilter(req, res);
        } finally {
            MDC.remove(CommonConstants.TRACE_ID);
        }
    }
}
