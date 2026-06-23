package com.cw.aggregator;

import com.cw.api.ApiProvider;
import com.cw.model.AggregatedData;
import okhttp3.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataAggregatorTest
{
    private static ApiProvider providerWith(String name, String url, Map< String, String > params)
    {
        return new ApiProvider()
        {
            public String getName() { return name; }
            public String getBaseUrl() { return url; }
            public Map< String, String > getDefaultParams() { return params; }
        };
    }

    @Test
    void fetch_invalidBaseUrl_throwsIOException()
    {
        DataAggregator aggregator = new DataAggregator();
        ApiProvider bad = providerWith("bad", "not a url", Collections.emptyMap());
        assertThrows(IOException.class, () -> aggregator.fetch(bad));
    }

    @Test
    void fetch_successfulResponse_returnsAggregatedData() throws IOException
    {
        String json = "{\"key\":\"value\"}";
        OkHttpClient mockClient = mockClientReturning(200, json);

        DataAggregator aggregator = new DataAggregator(mockClient);
        ApiProvider provider = providerWith("test-api",
                "https://example.com/api", Collections.emptyMap());

        AggregatedData result = aggregator.fetch(provider);

        assertNotNull(result);
        assertEquals("test-api", result.source());
        assertNotNull(result.id());
        assertNotNull(result.timestamp());
        assertEquals("value", result.data().get("key").asText());
    }

    @Test
    void fetch_providerWithQueryParams_requestBuiltCorrectly() throws IOException
    {
        String json = "{\"temp\":20}";
        OkHttpClient mockClient = mockClientReturning(200, json);

        DataAggregator aggregator = new DataAggregator(mockClient);
        ApiProvider provider = providerWith("weather",
                "https://api.open-meteo.com/v1/forecast",
                Map.of("latitude", "59.9", "longitude", "30.3"));

        AggregatedData result = aggregator.fetch(provider);
        assertEquals("weather", result.source());
    }

    @Test
    void fetch_httpErrorCode_throwsIOException()
    {
        OkHttpClient mockClient = mockClientReturning(500, "");

        DataAggregator aggregator = new DataAggregator(mockClient);
        ApiProvider provider = providerWith("fail-api",
                "https://example.com/api", Collections.emptyMap());

        IOException ex = assertThrows(IOException.class, () -> aggregator.fetch(provider));
        assertTrue(ex.getMessage().contains("500"));
    }

    @Test
    void fetch_http404_throwsIOException()
    {
        OkHttpClient mockClient = mockClientReturning(404, "");

        DataAggregator aggregator = new DataAggregator(mockClient);
        ApiProvider provider = providerWith("notfound",
                "https://example.com/missing", Collections.emptyMap());

        assertThrows(IOException.class, () -> aggregator.fetch(provider));
    }

    @Test
    void fetch_emptyBody_throwsIOException()
    {
        OkHttpClient mockClient = mockClientWithNullBody();

        DataAggregator aggregator = new DataAggregator(mockClient);
        ApiProvider provider = providerWith("empty",
                "https://example.com/api", Collections.emptyMap());

        IOException ex = assertThrows(IOException.class, () -> aggregator.fetch(provider));
        assertTrue(ex.getMessage().toLowerCase().contains("empty"));
    }

    private OkHttpClient mockClientReturning(int code, String bodyStr)
    {
        try
        {
            ResponseBody body = ResponseBody.create(bodyStr,
                    MediaType.parse("application/json"));
            Response response = new Response.Builder()
                    .request(new Request.Builder().url("https://example.com").build())
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message(code == 200 ? "OK" : "Error")
                    .body(body)
                    .build();

            Call call = mock(Call.class);
            when(call.execute()).thenReturn(response);

            OkHttpClient client = mock(OkHttpClient.class);
            when(client.newCall(any())).thenReturn(call);
            return client;
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private OkHttpClient mockClientWithNullBody()
    {
        try
        {
            Response response = new Response.Builder()
                    .request(new Request.Builder().url("https://example.com").build())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(null)
                    .build();

            Call call = mock(Call.class);
            when(call.execute()).thenReturn(response);

            OkHttpClient client = mock(OkHttpClient.class);
            when(client.newCall(any())).thenReturn(call);
            return client;
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }
}
