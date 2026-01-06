package com.example.empleabilidad.application.port.in;

import java.util.UUID;

public interface DeleteTaskUseCase {
    void delete(UUID taskId);
}
