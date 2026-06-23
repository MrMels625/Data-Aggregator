package com.cw.storage;

import com.cw.model.AggregatedData;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.*;

class CsvSerializer
{
    List< Map< String, String > > toRows(AggregatedData d)
    {
        List< Map< String, String > > rows = new ArrayList<>();
        for (Map< String, String > dataRow: denormalize("data", d.data()))
        {
            Map< String, String > row = new LinkedHashMap<>();
            row.put("id", d.id());
            row.put("source", d.source());
            row.put("timestamp", d.timestamp());
            row.putAll(dataRow);
            rows.add(row);
        }
        return rows;
    }

    private List< Map< String, String > > denormalize(String prefix, JsonNode node)
    {
        if (node.isObject())
        {
            List< Map< String, String > > result = new ArrayList<>();
            result.add(new LinkedHashMap<>());

            for (Map.Entry< String, JsonNode > entry: node.properties())
            {
                String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                List< Map< String, String > > childRows = denormalize(key, entry.getValue());

                List< Map< String, String > > combined = new ArrayList<>();
                for (Map< String, String > existing: result)
                {
                    for (Map< String, String > child: childRows)
                    {
                        Map< String, String > merged = new LinkedHashMap<>(existing);
                        merged.putAll(child);
                        combined.add(merged);
                    }
                }
                result = combined;
            }
            return result;
        }
        else if (node.isArray())
        {
            List< Map< String, String > > result = new ArrayList<>();
            for (JsonNode element: node)
            {
                result.addAll(denormalize(prefix, element));
            }
            return result.isEmpty() ? List.of(new LinkedHashMap<>()) : result;
        }
        else
        {
            Map< String, String > map = new LinkedHashMap<>();
            map.put(prefix, node.isNull() ? "" : node.asText());
            return List.of(map);
        }
    }
}
