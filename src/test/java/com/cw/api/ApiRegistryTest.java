package com.cw.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiRegistryTest
{
    private ApiRegistry registry;

    @BeforeEach
    void setUp()
    {
        registry = new ApiRegistry();
    }

    @Test
    void getProvider_validId1_returnsWeatherApi()
    {
        ApiProvider provider = registry.getProvider("1");
        assertNotNull(provider);
        assertEquals("weather", provider.getName());
    }

    @Test
    void getProvider_validId2_returnsUserApi()
    {
        ApiProvider provider = registry.getProvider("2");
        assertNotNull(provider);
        assertEquals("random users", provider.getName());
    }

    @Test
    void getProvider_validId3_returnsMealApi()
    {
        ApiProvider provider = registry.getProvider("3");
        assertNotNull(provider);
        assertEquals("random meals", provider.getName());
    }

    @Test
    void getProvider_invalidId_returnsNull()
    {
        assertNull(registry.getProvider("99"));
        assertNull(registry.getProvider("0"));
        assertNull(registry.getProvider(""));
        assertNull(registry.getProvider("abc"));
    }

    @Test
    void getProvider_allRegistered_haveNonNullBaseUrl()
    {
        for (String id: new String[]{"1", "2", "3"})
        {
            ApiProvider p = registry.getProvider(id);
            assertNotNull(p);
            assertNotNull(p.getBaseUrl());
            assertFalse(p.getBaseUrl().isBlank());
        }
    }

    @Test
    void getProvider_allRegistered_haveNonNullParams()
    {
        for (String id: new String[]{"1", "2", "3"})
        {
            ApiProvider p = registry.getProvider(id);
            assertNotNull(p);
            assertNotNull(p.getDefaultParams());
        }
    }

    @Test
    void printMenu_doesNotThrow()
    {
        assertDoesNotThrow(() -> registry.printMenu());
    }
}
