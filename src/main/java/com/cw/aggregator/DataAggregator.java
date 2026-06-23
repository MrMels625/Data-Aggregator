package com.cw.aggregator;

import com.cw.api.ApiProvider;
import com.cw.model.AggregatedData;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;

public class DataAggregator
{
    private final OkHttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public DataAggregator()
    {
        this.client = new OkHttpClient();
    }

    public DataAggregator(OkHttpClient client)
    {
        this.client = client;
    }

    public AggregatedData fetch(ApiProvider provider) throws IOException
    {
        HttpUrl baseHttpUrl = HttpUrl.parse(provider.getBaseUrl());
        if (baseHttpUrl == null)
        {
            throw new IOException("Invalid base URL for provider " + provider.getName());
        }
        HttpUrl.Builder urlBuilder = baseHttpUrl.newBuilder();
        provider.getDefaultParams().forEach(urlBuilder::addQueryParameter);

        Request request = new Request.Builder().url(urlBuilder.build()).build();
        try (Response response = client.newCall(request).execute())
        {
            if (!response.isSuccessful())
            {
                throw new IOException("HTTP Error: " + response.code());
            }
            ResponseBody body = response.body();
            if (body == null)
            {
                throw new IOException("Empty response body from " + provider.getName());
            }
            JsonNode jsonResponse = mapper.readTree(body.string());
            return new AggregatedData(provider.getName(), jsonResponse);
        }
    }
}
