package com.nexora.crm.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Shared controller helpers for forwarding to JSP views and managing PRG flash messages.
 */
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String FLASH_TYPE_KEY = "flashType";
    private static final String FLASH_MSG_KEY = "flashMessage";

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String viewPath)
            throws ServletException, IOException {
        consumeFlash(req);
        req.getRequestDispatcher("/WEB-INF/views/" + viewPath).forward(req, resp);
    }

    protected void setFlash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute(FLASH_TYPE_KEY, type);
        session.setAttribute(FLASH_MSG_KEY, message);
    }

    protected void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object type = session.getAttribute(FLASH_TYPE_KEY);
        Object message = session.getAttribute(FLASH_MSG_KEY);
        if (type != null && message != null) {
            req.setAttribute(FLASH_TYPE_KEY, type);
            req.setAttribute(FLASH_MSG_KEY, message);
            session.removeAttribute(FLASH_TYPE_KEY);
            session.removeAttribute(FLASH_MSG_KEY);
        }
    }
}
