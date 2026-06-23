package com.cw.model;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record AggregatedData(
    String id,
    String source,
    String timestamp,
    JsonNode data
)
{
    public AggregatedData(String source, JsonNode data)
    {
        this(UUID.randomUUID().toString(), source, Instant.now().toString(), data);
    }
}
