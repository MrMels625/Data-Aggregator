package com.cw.cli;

import com.cw.aggregator.DataAggregator;
import com.cw.api.ApiProvider;
import com.cw.api.ApiRegistry;
import com.cw.model.AggregatedData;
import com.cw.storage.DataStorage;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaseRunModeTest
{
    private static class ConcreteRunMode extends BaseRunMode
    {
        @Override
        public void run(ApiRegistry registry, DataAggregator aggregator, DataStorage storage) {}

        public List<ApiProvider> testResolveProviders(List<String> choices, ApiRegistry registry)
        {
            return resolveProviders(choices, registry);
        }

        public boolean testFetchAndSave(
                List<String> choices, String format, boolean append,
                ApiRegistry registry, DataAggregator aggregator, DataStorage storage
        ) throws IOException
        {
            return fetchAndSave(choices, format, append, registry, aggregator, storage);
        }
    }

    @Mock
    private ApiRegistry registry;
    @Mock
    private ApiProvider provider;
    @Mock
    private DataAggregator aggregator;
    @Mock
    private DataStorage storage;

    private ConcreteRunMode mode;

    @BeforeEach
    void setUp()
    {
        mode = new ConcreteRunMode();
    }

    @Test
    void resolveProviders_validIds_returnsMatchingProviders()
    {
        when(registry.getProvider("1")).thenReturn(provider);
        when(registry.getProvider("2")).thenReturn(provider);

        List< ApiProvider > result = mode.testResolveProviders(List.of("1", "2"), registry);

        assertEquals(2, result.size());
    }

    @Test
    void resolveProviders_unknownId_skipped()
    {
        when(registry.getProvider("99")).thenReturn(null);

        List< ApiProvider > result = mode.testResolveProviders(List.of("99"), registry);

        assertTrue(result.isEmpty());
    }

    @Test
    void resolveProviders_mixedValidAndInvalid_onlyValidReturned()
    {
        when(registry.getProvider("1")).thenReturn(provider);
        when(registry.getProvider("X")).thenReturn(null);

        List<ApiProvider> result = mode.testResolveProviders(List.of("1", "X"), registry);

        assertEquals(1, result.size());
    }

    @Test
    void resolveProviders_emptyChoices_emptyResult()
    {
        List<ApiProvider> result = mode.testResolveProviders(List.of(), registry);
        assertTrue(result.isEmpty());
    }

    @Test
    void fetchAndSave_validChoice_returnsTrue() throws IOException
    {
        AggregatedData data = new AggregatedData("src", JsonNodeFactory.instance.objectNode());
        when(registry.getProvider("1")).thenReturn(provider);
        when(aggregator.fetch(provider)).thenReturn(data);

        boolean result = mode.testFetchAndSave(
                List.of("1"), "json", false, registry, aggregator, storage);

        assertTrue(result);
        verify(storage).save(anyList(), eq("json"), eq(false));
    }

    @Test
    void fetchAndSave_allInvalidChoices_returnsFalse() throws IOException
    {
        when(registry.getProvider(anyString())).thenReturn(null);

        boolean result = mode.testFetchAndSave(
                List.of("99"), "json", false, registry, aggregator, storage);

        assertFalse(result);
        verify(storage, never()).save(any(), any(), anyBoolean());
    }

    @Test
    void fetchAndSave_appendMode_storageCalledWithAppendTrue() throws IOException
    {
        AggregatedData data = new AggregatedData("src", JsonNodeFactory.instance.objectNode());
        when(registry.getProvider("1")).thenReturn(provider);
        when(aggregator.fetch(provider)).thenReturn(data);

        mode.testFetchAndSave(List.of("1"), "csv", true, registry, aggregator, storage);

        verify(storage).save(anyList(), eq("csv"), eq(true));
    }

    @Test
    void fetchAndSave_multipleChoices_allFetched() throws IOException
    {
        AggregatedData data = new AggregatedData("src", JsonNodeFactory.instance.objectNode());
        when(registry.getProvider("1")).thenReturn(provider);
        when(registry.getProvider("2")).thenReturn(provider);
        when(aggregator.fetch(provider)).thenReturn(data);

        mode.testFetchAndSave(List.of("1", "2"), "json", false, registry, aggregator, storage);

        verify(aggregator, times(2)).fetch(provider);
        verify(storage).save(argThat(list -> list.size() == 2), any(), anyBoolean());
    }

    @Test
    void fetchAndSave_aggregatorThrows_propagatesIOException() throws IOException
    {
        when(registry.getProvider("1")).thenReturn(provider);
        when(aggregator.fetch(provider)).thenThrow(new IOException("network error"));

        assertThrows(IOException.class, () ->
                mode.testFetchAndSave(List.of("1"), "json", false, registry, aggregator, storage));
    }
}
