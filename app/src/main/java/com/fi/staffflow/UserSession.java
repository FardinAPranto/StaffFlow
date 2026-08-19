package com.fi.staffflow;

import com.fi.staffflow.model.User;

public class UserSession {

    private static User currentUser;

    private UserSession() {
        // Prevent object creation
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isOwner() {

        return currentUser != null
                && "OWNER".equalsIgnoreCase(
                currentUser.getRole()
        );
    }

    public static boolean isStaff() {

        return currentUser != null
                && "STAFF".equalsIgnoreCase(
                currentUser.getRole()
        );
    }

    public static String getUserId() {

        if (currentUser == null) {
            return "";
        }

        return currentUser.getUserId();
    }

    public static String getUserName() {

        if (currentUser == null) {
            return "";
        }

        return currentUser.getName();
    }

    public static String getUserRole() {

        if (currentUser == null) {
            return "";
        }

        return currentUser.getRole();
    }

    public static void clear() {
        currentUser = null;
    }
}