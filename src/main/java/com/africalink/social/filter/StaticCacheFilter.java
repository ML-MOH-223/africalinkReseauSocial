package com.africalink.social.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Active un cache navigateur optimal sur les ressources statiques (/assets/*)
 * pour un chargement quasi instantané lors de la navigation.
 */
@WebFilter(filterName = "StaticCacheFilter", urlPatterns = {"/assets/*"})
public class StaticCacheFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String query = request.getQueryString();
        if (query != null && query.contains("v=")) {
            response.setHeader("Cache-Control", "public, max-age=31536000, immutable");
        } else {
            response.setHeader("Cache-Control", "public, max-age=604800");
        }

        chain.doFilter(servletRequest, servletResponse);
    }
}
