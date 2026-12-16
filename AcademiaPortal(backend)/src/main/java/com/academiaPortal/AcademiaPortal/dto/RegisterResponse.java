
package com.academiaPortal.AcademiaPortal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class RegisterResponse {

    private Long userId;

    private String email;

    private String message;
}
