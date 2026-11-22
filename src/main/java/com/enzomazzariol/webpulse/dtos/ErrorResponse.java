package com.enzomazzariol.webpulse.dtos;

import java.time.LocalDateTime;

public record ErrorResponse(int status,
                            String error,
                            String message,
                            LocalDateTime timestamp
                            ) {
}
