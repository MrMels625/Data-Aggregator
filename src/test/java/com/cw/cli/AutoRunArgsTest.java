package com.cw.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AutoRunArgsTest
{
    @Test
    void parse_minimalArgs_defaultsApplied()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "json"});
        assertEquals(List.of("1"), args.choices());
        assertEquals("json", args.format());
        assertFalse(args.append());
        assertEquals(1, args.maxConcurrent());
        assertEquals(10, args.intervalSeconds());
    }

    @Test
    void parse_csvFormat_accepted()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"2", "csv"});
        assertEquals("csv", args.format());
    }

    @Test
    void parse_multipleChoices_allParsed()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "2", "3", "json"});
        assertEquals(List.of("1", "2", "3"), args.choices());
    }

    @Test
    void parse_appendTrue_flagSet()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "json", "true"});
        assertTrue(args.append());
    }

    @Test
    void parse_appendFalse_flagNotSet()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "csv", "false"});
        assertFalse(args.append());
    }

    @Test
    void parse_maxConcurrentAndInterval_bothParsed()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "json", "false", "5", "30"});
        assertEquals(5, args.maxConcurrent());
        assertEquals(30, args.intervalSeconds());
    }

    @Test
    void parse_zeroIntervalSeconds_allowed()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "json", "false", "1", "0"});
        assertEquals(0, args.intervalSeconds());
    }

    @Test
    void parse_noChoices_emptyChoicesList()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"json"});
        assertTrue(args.choices().isEmpty());
    }

    @Test
    void parse_formatCaseInsensitive_normalizedToLower()
    {
        AutoRunArgs args = AutoRunArgs.parse(new String[]{"1", "JSON"});
        assertEquals("json", args.format());
    }

    @ParameterizedTest
    @ValueSource(strings = {"xml", "txt", "yaml", ""})
    void parse_invalidFormat_throwsIllegalArgument(String format)
    {
        assertThrows(IllegalArgumentException.class,
                () -> AutoRunArgs.parse(new String[]{"1", format}));
    }

    @Test
    void parse_onlyChoices_noFormat_throws()
    {
        assertThrows(IllegalArgumentException.class,
                () -> AutoRunArgs.parse(new String[]{"1", "2"}));
    }

    @Test
    void parse_emptyArgs_throws()
    {
        assertThrows(IllegalArgumentException.class,
                () -> AutoRunArgs.parse(new String[]{}));
    }

    @Test
    void parse_maxConcurrentZero_throws()
    {
        assertThrows(IllegalArgumentException.class,
                () -> AutoRunArgs.parse(new String[]{"1", "json", "false", "0"}));
    }

    @Test
    void parse_maxConcurrentNegative_throws()
    {
        assertThrows(IllegalArgumentException.class,
                () -> AutoRunArgs.parse(new String[]{"1", "json", "false", "-1"}));
    }

    @Test
    void parse_negativeInterval_throws()
    {
        assertThrows(IllegalArgumentException.class,
                () -> AutoRunArgs.parse(new String[]{"1", "json", "false", "1", "-5"}));
    }

    @Test
    void parse_nonNumericMaxConcurrent_throws()
    {
        assertThrows(NumberFormatException.class,
                () -> AutoRunArgs.parse(new String[]{"1", "json", "false", "abc"}));
    }

    @Test
    void parse_nonNumericInterval_throws()
    {
        assertThrows(NumberFormatException.class,
                () -> AutoRunArgs.parse(new String[]{"1", "json", "false", "2", "xyz"}));
    }
}
