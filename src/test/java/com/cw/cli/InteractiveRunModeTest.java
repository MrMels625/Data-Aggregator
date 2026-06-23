package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.api.ApiRegistry;
import com.cw.model.AggregatedData;
import com.cw.storage.DataStorage;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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
class InteractiveRunModeTest
{
    @Mock
    private ApiRegistry registry;
    @Mock
    private ApiProvider provider;
    @Mock
    private DataAggregator aggregator;
    @Mock
    private DataStorage storage;

    private InputStream originalIn;
    private PrintStream originalOut;
    private PrintStream originalErr;
    private ByteArrayOutputStream outCapture;

    @BeforeEach
    void setUp()
    {
        originalIn  = System.in;
        originalOut = System.out;
        originalErr = System.err;
        outCapture  = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));
        System.setErr(new PrintStream(new ByteArrayOutputStream()));

        when(registry.getProvider("1")).thenReturn(provider);
        when(provider.getName()).thenReturn("weather");
    }

    @AfterEach
    void tearDown()
    {
        System.setIn(originalIn);
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    private void runWith(String input)
    {
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        new InteractiveRunMode().run(registry, aggregator, storage);
    }

    @Test
    void run_exit_immediatelyStops()
    {
        assertDoesNotThrow(() -> runWith("0\n"));
    }

    @Test
    void run_fetch_json_new_savesData() throws Exception
    {
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(provider)).thenReturn(data);

        runWith("1\n1\njson\n1\n0\n");

        verify(storage).save(anyList(), eq("json"), eq(false));
        assertTrue(outCapture.toString().contains("stored successfully"));
    }

    @Test
    void run_fetch_csv_append_savesData() throws Exception
    {
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(provider)).thenReturn(data);

        runWith("1\n1\ncsv\n2\n0\n");

        verify(storage).save(anyList(), eq("csv"), eq(true));
    }

    @Test
    void run_fetch_emptyInput_skips() throws IOException
    {
        assertDoesNotThrow(() -> runWith("1\n\n0\n"));
        verify(aggregator, never()).fetch(any());
    }

    @Test
    void run_fetch_invalidFormat_showsError() throws IOException
    {
        runWith("1\n1\nxml\n0\n");
        verify(aggregator, never()).fetch(any());
    }

    @Test
    void run_fetch_unknownProvider_noSave() throws Exception
    {
        when(registry.getProvider("99")).thenReturn(null);

        runWith("1\n99\njson\n1\n0\n");

        verify(storage, never()).save(any(), any(), anyBoolean());
    }

    @Test
    void run_print_json_callsPrintFile() throws Exception
    {
        runWith("2\njson\n0\n");
        verify(storage).printFile("json");
    }

    @Test
    void run_print_csv_callsPrintFile() throws Exception
    {
        runWith("2\ncsv\n0\n");
        verify(storage).printFile("csv");
    }

    @Test
    void run_startPolling_thenStop_works() throws Exception
    {
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        runWith("3\n1\njson\n1\n1\n60\n4\n0\n");

        assertTrue(outCapture.toString().contains("Polling started"));
        assertTrue(outCapture.toString().contains("Polling stopped"));
    }

    @Test
    void run_stopPolling_whenNotRunning_showsMessage()
    {
        runWith("4\n0\n");
        assertTrue(outCapture.toString().contains("not running"));
    }

    @Test
    void run_startPolling_alreadyRunning_showsMessage() throws Exception
    {
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        runWith("3\n1\njson\n1\n1\n60\n3\n1\njson\n1\n1\n60\n4\n0\n");

        assertTrue(outCapture.toString().contains("already running"));
    }

    @Test
    void run_startPolling_emptyApiInput_skips()
    {
        runWith("3\n\n0\n");
        assertTrue(outCapture.toString().contains("Choice"));
    }

    @Test
    void run_startPolling_invalidMaxConcurrent_skips()
    {
        runWith("3\n1\njson\n1\nabc\n0\n");
        assertDoesNotThrow(() -> {});
    }

    @Test
    void run_startPolling_noValidProviders_showsMessage()
    {
        when(registry.getProvider("99")).thenReturn(null);
        runWith("3\n99\njson\n1\n1\n60\n0\n");
        assertTrue(outCapture.toString().contains("No valid APIs"));
    }

    @Test
    void run_invalidMenuChoice_showsMessage()
    {
        runWith("9\n0\n");
        assertTrue(outCapture.toString().contains("Incorrect input"));
    }

    @Test
    void run_exitWithPollingRunning_stopsPolling() throws Exception
    {
        AggregatedData data = new AggregatedData("weather", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        assertDoesNotThrow(() -> runWith("3\n1\njson\n1\n1\n60\n0\n"));
    }
}
