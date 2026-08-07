package com.trunova.idms.util;

import java.util.Set;

public class ValidationUtils {

    private static final Set<String> VALID_ROLES = Set.of("ADMIN", "MANAGER", "EMPLOYEE");

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidRole(String role) {
        return role != null && VALID_ROLES.contains(role.toUpperCase());
    }

    public static String sanitizeSearchQuery(String query) {
        if (query == null) return "";
        // Remove characters that could break MySQL FULLTEXT queries
        return query.replaceAll("[+\\-><()~*\"@]", " ").trim();
    }

    public static boolean isBlankOrNull(String value) {
        return value == null || value.isBlank();
    }
}
