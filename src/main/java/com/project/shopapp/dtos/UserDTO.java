package com.project.shopapp.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data // to String
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserDTO {

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("phone_number")
    private String phoneNumber;

    private String address;

    @NotBlank(message = "Password không được để trống")
    private String password;

    @JsonProperty("retype_password")
    private String retypePassword;

    @JsonProperty("Date_of_birth")
    private String DateOfBirth;

    @JsonProperty("facebook_acount_id")
    private Integer facebookAcountId;

    @JsonProperty("google_acount_id")
    private Integer googleAcountId;

    @NotNull(message = "role_id không được để trống")
    @JsonProperty("role_id")
    private Long roleId;
}
