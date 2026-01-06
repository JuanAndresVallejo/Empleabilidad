package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.UserDto;

import java.util.List;

public interface ListUsersUseCase {
    List<UserDto> list();
}
