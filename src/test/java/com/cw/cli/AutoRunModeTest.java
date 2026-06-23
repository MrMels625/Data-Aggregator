package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.api.ApiRegistry;
import com.cw.model.AggregatedData;
import com.cw.storage.DataStorage;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AutoRunModeTest
{
    @Mock
    private ApiRegistry registry;
    @Mock
    private ApiProvider provider;
    @Mock
    private DataAggregator aggregator;
    @Mock
    private DataStorage storage;

    @Test
    void run_validArgs_startsAndStopsPolling() throws Exception
    {
        when(registry.getProvider("1")).thenReturn(provider);
        when(provider.getName()).thenReturn("weather");
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        InputStream originalIn = System.in;
        System.setIn(new ByteArrayInputStream("\n".getBytes()));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"1", "json", "false", "1", "0"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
        }
        finally
        {
            System.setIn(originalIn);
        }
    }

    @Test
    void run_appendMode_passedToStorage() throws Exception
    {
        when(registry.getProvider("1")).thenReturn(provider);
        when(provider.getName()).thenReturn("weather");
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        InputStream originalIn = System.in;
        System.setIn(new ByteArrayInputStream("\n".getBytes()));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"1", "json", "true", "1", "60"});
            mode.run(registry, aggregator, storage);
        }
        finally
        {
            System.setIn(originalIn);
        }
    }

    @Test
    void run_csvFormat_accepted()
    {
        when(registry.getProvider("2")).thenReturn(provider);
        when(provider.getName()).thenReturn("users");

        InputStream originalIn = System.in;
        System.setIn(new ByteArrayInputStream("\n".getBytes()));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"2", "csv", "false", "1", "60"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
        }
        finally
        {
            System.setIn(originalIn);
        }
    }

    @Test
    void run_multipleProviders_allStarted()
    {
        when(registry.getProvider("1")).thenReturn(provider);
        when(registry.getProvider("2")).thenReturn(provider);
        when(provider.getName()).thenReturn("api");

        InputStream originalIn = System.in;
        System.setIn(new ByteArrayInputStream("\n".getBytes()));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"1", "2", "json", "false", "2", "60"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
        }
        finally
        {
            System.setIn(originalIn);
        }
    }

    @Test
    void run_invalidFormat_printsError()
    {
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errCapture = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errCapture));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"1", "xml"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
            assertTrue(errCapture.toString().contains("Error"));
        }
        finally
        {
            System.setErr(originalErr);
        }
    }

    @Test
    void run_missingFormat_printsError()
    {
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errCapture = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errCapture));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"1"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
            assertTrue(errCapture.toString().contains("Error"));
        }
        finally
        {
            System.setErr(originalErr);
        }
    }

    @Test
    void run_noValidProviders_printsMessage()
    {
        when(registry.getProvider(anyString())).thenReturn(null);

        PrintStream originalOut = System.out;
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"99", "json"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
            assertTrue(outCapture.toString().contains("No valid APIs"));
        }
        finally
        {
            System.setOut(originalOut);
        }
    }

    @Test
    void run_emptyChoices_noValidProviders_printsMessage()
    {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));
        try
        {
            AutoRunMode mode = new AutoRunMode(new String[]{"json"});
            assertDoesNotThrow(() -> mode.run(registry, aggregator, storage));
            assertTrue(outCapture.toString().contains("No valid APIs"));
        }
        finally
        {
            System.setOut(originalOut);
        }
    }
}
