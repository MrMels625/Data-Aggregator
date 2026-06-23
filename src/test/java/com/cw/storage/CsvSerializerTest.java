package com.cw.storage;

import com.cw.model.AggregatedData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CsvSerializerTest
{
    private CsvSerializer serializer;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp()
    {
        serializer = new CsvSerializer();
        mapper = new ObjectMapper();
    }

    @Test
    void toRows_singleFlatObject_containsMetaFields() throws Exception
    {
        AggregatedData data = make("weather", "{\"temp\":20}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(1, rows.size());
        Map<String, String> row = rows.getFirst();
        assertEquals(data.id(), row.get("id"));
        assertEquals("weather", row.get("source"));
        assertEquals(data.timestamp(), row.get("timestamp"));
    }

    @Test
    void toRows_flatObject_singleRowWithDotPrefixedKeys() throws Exception
    {
        AggregatedData data = make("src", "{\"a\":\"1\",\"b\":\"2\"}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(1, rows.size());
        assertEquals("1", rows.getFirst().get("data.a"));
        assertEquals("2", rows.getFirst().get("data.b"));
    }

    @Test
    void toRows_nestedObject_flattenedWithDotNotation() throws Exception
    {
        AggregatedData data = make("src", "{\"location\":{\"city\":\"NYC\",\"lat\":40.7}}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(1, rows.size());
        assertEquals("NYC", rows.getFirst().get("data.location.city"));
        assertEquals("40.7", rows.getFirst().get("data.location.lat"));
    }

    @Test
    void toRows_arrayOfObjects_oneRowPerElement() throws Exception
    {
        AggregatedData data = make("meals",
                "{\"items\":[{\"name\":\"pasta\"},{\"name\":\"soup\"}]}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(2, rows.size());
        assertEquals("pasta", rows.get(0).get("data.items.name"));
        assertEquals("soup", rows.get(1).get("data.items.name"));
    }

    @Test
    void toRows_arrayElement_metaFieldsRepeated() throws Exception
    {
        AggregatedData data = make("src", "{\"items\":[{\"v\":1},{\"v\":2}]}");
        List< Map< String, String > > rows = serializer.toRows(data);

        assertEquals(data.id(), rows.get(0).get("id"));
        assertEquals(data.id(), rows.get(1).get("id"));
    }


    @Test
    void toRows_emptyArray_singleRowWithEmptyField() throws Exception
    {
        AggregatedData data = make("src", "{\"tags\":[]}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(1, rows.size());
    }

    @Test
    void toRows_nullValue_representedAsEmptyString() throws Exception
    {
        AggregatedData data = make("src", "{\"field\":null}");
        List< Map< String, String > > rows = serializer.toRows(data);

        assertEquals("", rows.getFirst().get("data.field"));
    }

    @Test
    void toRows_deeplyNested_correctKeyPath() throws Exception
    {
        AggregatedData data = make("src",
                "{\"a\":{\"b\":{\"c\":\"deep\"}}}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(1, rows.size());
        assertEquals("deep", rows.getFirst().get("data.a.b.c"));
    }

    @Test
    void toRows_topLevelFieldAndArray_crossProduct() throws Exception
    {
        AggregatedData data = make("src",
                "{\"name\":\"X\",\"items\":[{\"v\":1},{\"v\":2}]}");
        List<Map<String, String>> rows = serializer.toRows(data);

        assertEquals(2, rows.size());
        assertEquals("X", rows.get(0).get("data.name"));
        assertEquals("X", rows.get(1).get("data.name"));
    }

    private AggregatedData make(String source, String json) throws Exception
    {
        return new AggregatedData(source, mapper.readTree(json));
    }
}
