package com.cw.storage;

import com.cw.model.AggregatedData;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

public class DataStorage
{
    private final ObjectMapper mapper = new ObjectMapper();
    private final CsvSerializer csvSerializer = new CsvSerializer();
    private final ReentrantLock lock = new ReentrantLock();
    private final Path outputDir;

    public DataStorage()
    {
        this.outputDir = Path.of(".");
    }

    public DataStorage(Path outputDir)
    {
        this.outputDir = outputDir;
    }

    public void save(List< AggregatedData > results, String format, boolean append) throws IOException
    {
        lock.lock();
        try
        {
            File file = outputDir.resolve("output." + format).toFile();
            switch (format)
            {
                case "json" -> saveJson(file, results, append);
                case "csv"  -> saveCsv(file, results, append);
                default     -> throw new IllegalArgumentException("Unknown format: " + format);
            }
        }
        finally
        {
            lock.unlock();
        }
    }

    private void saveJson(File file, List< AggregatedData > results, boolean append) throws IOException
    {
        List< AggregatedData > allData = new ArrayList<>();
        if (append && file.exists() && file.length() > 0)
        {
            allData.addAll(Arrays.asList(mapper.readValue(file, AggregatedData[].class)));
        }
        allData.addAll(results);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, allData);
    }

    private void saveCsv(File file, List< AggregatedData > results, boolean append) throws IOException
    {
        List< Map< String, String > > allRows = new ArrayList<>();
        for (AggregatedData d: results)
        {
            allRows.addAll(csvSerializer.toRows(d));
        }

        Set< String > headers = new LinkedHashSet<>();
        for (Map< String, String > row: allRows)
        {
            headers.addAll(row.keySet());
        }

        boolean isNew = !file.exists() || file.length() == 0;
        try (FileWriter fw = new FileWriter(file, append))
        {
            if (isNew)
            {
                fw.write(String.join(",", headers) + "\n");
            }
            for (Map< String, String > row: allRows)
            {
                List< String > values = new ArrayList<>();
                for (String header: headers)
                {
                    String val = row.getOrDefault(header, "");
                    if (val.contains(",") || val.contains("\"") || val.contains("\n"))
                    {
                        val = "\"" + val.replace("\"", "\"\"") + "\"";
                    }
                    values.add(val);
                }
                fw.write(String.join(",", values) + "\n");
            }
        }
    }

    public void printFile(String format) throws IOException
    {
        File file = outputDir.resolve("output." + format).toFile();
        if (!file.exists())
        {
            System.out.println("File output." + format + " doesn't exist.");
            return;
        }
        System.out.println(new String(Files.readAllBytes(file.toPath())));
    }
}
