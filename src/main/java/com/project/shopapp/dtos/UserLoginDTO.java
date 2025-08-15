package com.project.shopapp.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data // to String
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginDTO {

    @NotBlank(message = "Password không được để trống")
    private String password;

    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("role_id")
    private Long roleId;

}
