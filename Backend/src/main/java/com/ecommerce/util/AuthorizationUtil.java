package com.ecommerce.util;

import com.ecommerce.entity.User;
import com.ecommerce.enums.Role;
import com.ecommerce.exception.AccessDeniedException;

public class AuthorizationUtil {
    public static void verifySelfOrAdmin(User currentUser, Long targetUserId) {
        if (currentUser == null) {
            throw new AccessDeniedException("Access Denied: Authentication required");
        }
        if (!currentUser.getId().equals(targetUserId) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Access Denied: not your resource");
        }
    }
}
