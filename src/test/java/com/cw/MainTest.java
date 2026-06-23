package com.cw;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class MainTest
{
    @Test
    void main_noArgs_launchesInteractiveModeAndExits()
    {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        System.setIn(new ByteArrayInputStream("0\n".getBytes()));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try
        {
            assertDoesNotThrow(() -> Main.main(new String[]{}));
        }
        finally
        {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void main_oneArg_launchesInteractiveModeAndExits()
    {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        System.setIn(new ByteArrayInputStream("0\n".getBytes()));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try
        {
            assertDoesNotThrow(() -> Main.main(new String[]{"1"}));
        }
        finally
        {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void main_twoArgs_launchesAutoMode()
    {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        System.setIn(new ByteArrayInputStream("\n".getBytes()));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try
        {
            assertDoesNotThrow(() -> Main.main(new String[]{"json", "false"}));
        }
        finally
        {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void main_validAutoArgs_startsAndStops()
    {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        System.setIn(new ByteArrayInputStream("\n".getBytes()));
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try
        {
            assertDoesNotThrow(() -> Main.main(new String[]{"99", "json"}));
        }
        finally
        {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }
}
