package com.filemanadger.logging;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.IOException;

/**
 * Сохраняет фактический HTTP-статус ответа для логирования.
 */
public class HttpStatusCaptureResponseWrapper extends HttpServletResponseWrapper {

    private int httpStatus = HttpServletResponse.SC_OK;

    public HttpStatusCaptureResponseWrapper(HttpServletResponse response) {
        super(response);
    }

    @Override
    public void setStatus(int sc) {
        httpStatus = sc;
        super.setStatus(sc);
    }

    @Override
    public void sendError(int sc) throws IOException {
        httpStatus = sc;
        super.sendError(sc);
    }

    @Override
    public void sendError(int sc, String msg) throws IOException {
        httpStatus = sc;
        super.sendError(sc, msg);
    }

    @Override
    public void sendRedirect(String location) throws IOException {
        httpStatus = HttpServletResponse.SC_MOVED_TEMPORARILY;
        super.sendRedirect(location);
    }

    public int getCapturedStatus() {
        return httpStatus;
    }
}
