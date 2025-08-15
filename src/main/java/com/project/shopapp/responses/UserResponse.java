package com.project.shopapp.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.project.shopapp.models.Role;
import com.project.shopapp.models.User;
import jakarta.persistence.MappedSuperclass;
import lombok.*;

import java.util.Date;

@Data // to String
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@MappedSuperclass
@Builder
public class UserResponse {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("full_name")
    private String fullName;

    @JsonProperty("phone_number")
    private String phoneNumber;

    @JsonProperty("address")
    private String address;

    @JsonProperty("active")
    private Boolean active;

    @JsonProperty("Date_of_birth")
    private Date DateOfBirth;

    @JsonProperty("facebook_acount_id")
    private int facebookAcountId;

    @JsonProperty("google_acount_id")
    private int googleAcountId;

    @JsonProperty("role_id")
    private Role roleId;

    public static UserResponse fromUser(User user){
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .active(user.getActive())
                .DateOfBirth(user.getDateOfBirth())
                .facebookAcountId(user.getFacebookAcountId())
                .googleAcountId(user.getGoogleAcountId())
                .roleId(user.getRole())
                .build();
    }

}

