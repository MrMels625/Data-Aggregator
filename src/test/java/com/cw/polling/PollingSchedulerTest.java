package com.cw.polling;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.model.AggregatedData;
import com.cw.storage.DataStorage;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PollingSchedulerTest
{
    @Mock
    private DataAggregator aggregator;
    @Mock
    private DataStorage storage;
    @Mock
    private ApiProvider provider;

    private PollingScheduler scheduler;

    @AfterEach
    void tearDown()
    {
        if (scheduler != null && scheduler.isRunning())
        {
            scheduler.stop();
        }
    }

    @Test
    void isRunning_beforeStart_isFalse()
    {
        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        assertFalse(scheduler.isRunning());
    }

    @Test
    void isRunning_afterStart_isTrue()
    {
        when(provider.getName()).thenReturn("test-api");
        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        scheduler.start(List.of(provider), "json", false);
        assertTrue(scheduler.isRunning());
    }

    @Test
    void isRunning_afterStop_isFalse()
    {
        when(provider.getName()).thenReturn("test-api");
        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        scheduler.start(List.of(provider), "json", false);
        scheduler.stop();
        assertFalse(scheduler.isRunning());
    }

    @Test
    void start_calledTwice_secondCallIgnored() throws IOException
    {
        when(provider.getName()).thenReturn("test-api");
        AggregatedData data = new AggregatedData("test-api", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        scheduler.start(List.of(provider), "json", false);
        scheduler.start(List.of(provider), "json", false); // второй вызов — no-op

        assertTrue(scheduler.isRunning());
    }

    @Test
    void stop_calledTwice_noException()
    {
        when(provider.getName()).thenReturn("test-api");
        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        scheduler.start(List.of(provider), "json", false);
        scheduler.stop();
        assertDoesNotThrow(() -> scheduler.stop());
    }

    @Test
    void start_withShortInterval_fetchIsCalledAtLeastOnce() throws Exception
    {
        when(provider.getName()).thenReturn("test-api");
        AggregatedData data = new AggregatedData("test-api", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        scheduler = new PollingScheduler(1, 0, aggregator, storage);
        scheduler.start(List.of(provider), "json", false);

        TimeUnit.MILLISECONDS.sleep(300);
        scheduler.stop();

        verify(aggregator, atLeastOnce()).fetch(provider);
        verify(storage, atLeastOnce()).save(anyList(), eq("json"), eq(false));
    }

    @Test
    void start_appendMode_storageCalledWithAppend() throws Exception
    {
        when(provider.getName()).thenReturn("test-api");
        AggregatedData data = new AggregatedData("test-api", JsonNodeFactory.instance.objectNode());
        when(aggregator.fetch(any())).thenReturn(data);

        scheduler = new PollingScheduler(1, 0, aggregator, storage);
        scheduler.start(List.of(provider), "csv", true);

        TimeUnit.MILLISECONDS.sleep(300);
        scheduler.stop();

        verify(storage, atLeastOnce()).save(anyList(), eq("csv"), eq(true));
    }

    @Test
    void start_aggregatorThrows_schedulerRemainsRunning() throws Exception
    {
        when(provider.getName()).thenReturn("test-api");
        when(aggregator.fetch(any())).thenThrow(new IOException("network error"));

        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        scheduler.start(List.of(provider), "json", false);

        TimeUnit.MILLISECONDS.sleep(200);

        assertTrue(scheduler.isRunning());
    }

    @Test
    void start_emptyProviders_noFetchCalled() throws Exception
    {
        scheduler = new PollingScheduler(1, 60, aggregator, storage);
        scheduler.start(List.of(), "json", false);

        TimeUnit.MILLISECONDS.sleep(100);

        verify(aggregator, never()).fetch(any());
    }
}
