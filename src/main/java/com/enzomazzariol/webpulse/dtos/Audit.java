package com.enzomazzariol.webpulse.dtos;

import java.time.LocalDateTime;

public record Audit(String url, int score, LocalDateTime date) {}


