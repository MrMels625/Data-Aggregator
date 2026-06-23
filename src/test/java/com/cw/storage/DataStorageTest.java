package com.cw.storage;

import com.cw.model.AggregatedData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataStorageTest
{
    @TempDir
    Path tempDir;

    private DataStorage storage;
    private ObjectMapper mapper;

    @BeforeEach
    void setUp()
    {
        storage = new DataStorage(tempDir);
        mapper = new ObjectMapper();
    }

    @Test
    void saveJson_newFile_writesValidArray() throws IOException
    {
        AggregatedData data = makeData("weather", "{\"temp\":20}");
        storage.save(List.of(data), "json", false);

        File out = tempDir.resolve("output.json").toFile();
        assertTrue(out.exists());
        AggregatedData[] saved = mapper.readValue(out, AggregatedData[].class);
        assertEquals(1, saved.length);
        assertEquals("weather", saved[0].source());
    }

    @Test
    void saveJson_appendMode_addsToExisting() throws IOException
    {
        AggregatedData d1 = makeData("api1", "{\"a\":1}");
        AggregatedData d2 = makeData("api2", "{\"b\":2}");
        storage.save(List.of(d1), "json", false);
        storage.save(List.of(d2), "json", true);

        AggregatedData[] saved = mapper.readValue(
                tempDir.resolve("output.json").toFile(), AggregatedData[].class);
        assertEquals(2, saved.length);
    }

    @Test
    void saveJson_overwriteMode_replacesFile() throws IOException
    {
        AggregatedData d1 = makeData("api1", "{\"a\":1}");
        AggregatedData d2 = makeData("api2", "{\"b\":2}");
        storage.save(List.of(d1), "json", false);
        storage.save(List.of(d2), "json", false);

        AggregatedData[] saved = mapper.readValue(
                tempDir.resolve("output.json").toFile(), AggregatedData[].class);
        assertEquals(1, saved.length);
        assertEquals("api2", saved[0].source());
    }

    @Test
    void saveJson_multipleRecords_allPresent() throws IOException
    {
        List<AggregatedData> batch = List.of(
                makeData("src1", "{\"x\":1}"),
                makeData("src2", "{\"y\":2}"),
                makeData("src3", "{\"z\":3}")
        );
        storage.save(batch, "json", false);

        AggregatedData[] saved = mapper.readValue(
                tempDir.resolve("output.json").toFile(), AggregatedData[].class);
        assertEquals(3, saved.length);
    }

    @Test
    void saveCsv_newFile_hasHeaderAndDataRow() throws IOException
    {
        AggregatedData data = makeData("meals", "{\"name\":\"pasta\"}");
        storage.save(List.of(data), "csv", false);

        List<String> lines = Files.readAllLines(tempDir.resolve("output.csv"));
        assertTrue(lines.size() >= 2, "Должны быть заголовок и хотя бы одна строка");
        assertTrue(lines.get(0).contains("source"));
        assertTrue(lines.get(1).contains("meals"));
    }

    @Test
    void saveCsv_appendMode_noExtraHeader() throws IOException
    {
        AggregatedData d1 = makeData("api1", "{\"v\":1}");
        AggregatedData d2 = makeData("api2", "{\"v\":2}");
        storage.save(List.of(d1), "csv", false);
        storage.save(List.of(d2), "csv", true);

        List<String> lines = Files.readAllLines(tempDir.resolve("output.csv"));
        long headerCount = lines.stream().filter(l -> l.startsWith("id,source")).count();
        assertEquals(1, headerCount);
        assertEquals(3, lines.size()); // header + 2 data rows
    }

    @Test
    void saveCsv_valueWithComma_isQuoted() throws IOException
    {
        AggregatedData data = makeData("src", "{\"city\":\"Saint-Petersburg, Russia\"}");
        storage.save(List.of(data), "csv", false);

        String content = Files.readString(tempDir.resolve("output.csv"));
        assertTrue(content.contains("\"Saint-Petersburg, Russia\""));
    }

    @Test
    void saveCsv_valueWithQuote_isEscaped() throws IOException
    {
        AggregatedData data = makeData("src", "{\"note\":\"say \\\"hello\\\"\"}");
        storage.save(List.of(data), "csv", false);

        String content = Files.readString(tempDir.resolve("output.csv"));
        assertTrue(content.contains("\"\""));
    }

    @Test
    void save_unknownFormat_throwsIllegalArgument()
    {
        AggregatedData data = makeData("api", "{\"k\":\"v\"}");
        assertThrows(IllegalArgumentException.class,
                () -> storage.save(List.of(data), "xml", false));
    }

    @Test
    void printFile_fileNotExists_printsMessage()
    {
        assertDoesNotThrow(() -> storage.printFile("json"));
    }

    @Test
    void printFile_existingFile_noException() throws IOException
    {
        AggregatedData data = makeData("src", "{\"k\":1}");
        storage.save(List.of(data), "json", false);
        assertDoesNotThrow(() -> storage.printFile("json"));
    }

    private AggregatedData makeData(String source, String jsonStr)
    {
        try
        {
            ObjectMapper m = new ObjectMapper();
            return new AggregatedData(source, m.readTree(jsonStr));
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }
}
