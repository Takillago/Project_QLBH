package com.project.shopapp.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project.shopapp.models.User;
import jakarta.persistence.MappedSuperclass;
import lombok.*;

@Data // to String
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
@Builder

public class RegisterResponse {
        @JsonProperty("message")
        private String message;

        @JsonProperty("user")
        private User user;
}
