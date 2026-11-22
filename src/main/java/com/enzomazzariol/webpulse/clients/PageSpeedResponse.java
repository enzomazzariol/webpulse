package com.enzomazzariol.webpulse.clients;

public record PageSpeedResponse(LighthouseResult lighthouseResult) {
}

record LighthouseResult(Categories categories) {}
record Categories(Performance performance) {}
record Performance(double score) {}