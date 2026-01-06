package com.example.empleabilidad.application.port.out;

import java.time.Instant;

public interface ClockPort {
    Instant now();
}
