package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.nio.file.Files;
import org.junit.Test;

public class ThemeRevisionTest {
    private static String token(String content) throws Exception {
        File file = File.createTempFile("theme", "revision");
        try {
            Files.write(file.toPath(), content.getBytes("US-ASCII"));
            return Config.revisionToken(file);
        } finally {
            file.delete();
        }
    }

    @Test public void lineBreakAtTheEndIsNotPartOfTheRevision() throws Exception {
        assertEquals("rev-17", token("rev-17"));
        assertEquals("rev-17", token("rev-17\n"));
        assertEquals("rev-17", token("rev-17\r\n"));
    }

    @Test public void emptyOrMissingIsAbsent() throws Exception {
        assertEquals("absent", token("\n"));
        assertEquals("absent", Config.revisionToken(null));
    }
}
