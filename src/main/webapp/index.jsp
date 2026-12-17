<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    if (session != null) {
        if (session.getAttribute("loggedInAdmin") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        if (session.getAttribute("loggedInCustomer") != null) {
            response.sendRedirect(request.getContextPath() + "/customer/dashboard");
            return;
        }
    }
    response.sendRedirect(request.getContextPath() + "/login");
%>
