package com.zorvyn.finance.dto;

import com.zorvyn.finance.model.Role;
import com.zorvyn.finance.model.UserStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class UserDto {

    public static class UserResponse {
        private Long id;
        private String name;
        private String email;
        private String role;
        private String status;
        private LocalDateTime createdAt;

        public UserResponse(Long id, String name, String email, String role, String status, LocalDateTime createdAt) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.status = status;
            this.createdAt = createdAt;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getStatus() { return status; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }

    public static class UpdateRoleRequest {
        @NotNull(message = "Role is required")
        private Role role;
        public UpdateRoleRequest() {}
        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
    }

    public static class UpdateStatusRequest {
        @NotNull(message = "Status is required")
        private UserStatus status;
        public UpdateStatusRequest() {}
        public UserStatus getStatus() { return status; }
        public void setStatus(UserStatus status) { this.status = status; }
    }
}
