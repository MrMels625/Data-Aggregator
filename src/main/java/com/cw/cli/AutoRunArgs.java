package com.cw.cli;

import java.util.List;

record AutoRunArgs(
    List< String > choices,
    String format,
    boolean append,
    int maxConcurrent,
    long intervalSeconds
)
{
    static AutoRunArgs parse(String[] args)
    {
        int i = 0;
        List< String > choices = new java.util.ArrayList<>();
        while (i < args.length && args[i].matches("\\d+"))
        {
            choices.add(args[i]);
            ++i;
        }

        if (i >= args.length)
        {
            throw new IllegalArgumentException("Format (json/csv) is missing.");
        }

        String format = args[i].toLowerCase();
        if (!format.equals("json") && !format.equals("csv"))
        {
            throw new IllegalArgumentException("Invalid format.");
        }
        ++i;

        boolean append = false;
        if (i < args.length && (args[i].equalsIgnoreCase("true") || args[i].equalsIgnoreCase("false")))
        {
            append = Boolean.parseBoolean(args[i]);
            ++i;
        }

        int maxConcurrent = 1;
        if (i < args.length)
        {
            maxConcurrent = Integer.parseInt(args[i]);
            if (maxConcurrent < 1)
            {
                throw new IllegalArgumentException("n must be >= 1.");
            }
            ++i;
        }

        long intervalSeconds = 10;
        if (i < args.length)
        {
            intervalSeconds = Long.parseLong(args[i]);
            if (intervalSeconds < 0)
            {
                throw new IllegalArgumentException("t must be >= 0.");
            }
        }

        return new AutoRunArgs(choices, format, append, maxConcurrent, intervalSeconds);
    }
}
