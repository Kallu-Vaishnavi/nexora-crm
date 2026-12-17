package com.nexora.crm.dao;

/**
 * Runtime exception wrapping JDBC/SQL failures from the DAO layer.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
