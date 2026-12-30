package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ContinueAppsTest {
    private static WatchNextItem item(String pkg, String title, boolean suggested) {
        WatchNextItem i = new WatchNextItem(1, title, null, pkg, pkg, null, null, 1, 1, 10, 0);
        i.suggested = suggested;
        return i;
    }

    private static String titles(List<WatchNextItem> row) {
        return row.stream().map(i -> i.title).collect(Collectors.joining(","));
    }

    private final List<WatchNextItem> all = Arrays.asList(item("hot", "h1", false), item("hot", "idea", true),
            item("yt", "y1", true), item("yt", "y2", true), item("prime", "p1", true));

    @Test public void continueFirstThenAppsInTurn() {
        assertEquals("h1,y1,p1,y2", titles(ContinueApps.arrange(all, Collections.emptySet())));
    }

    @Test public void switchedOffAppsLeave() {
        assertEquals("h1,p1", titles(ContinueApps.arrange(all, Collections.singleton("yt"))));
    }

    @Test public void saysWhatAnAppShares() {
        assertEquals("1 to continue", ContinueApps.status(all, "hot"));
        assertEquals("suggestions only", ContinueApps.status(all, "yt"));
        assertEquals("shares nothing yet", ContinueApps.status(all, "netflix"));
    }
}
