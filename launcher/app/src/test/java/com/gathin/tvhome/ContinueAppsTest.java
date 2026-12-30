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

    @Test public void startedAndSuggestedAreSeparateRows() {
        ContinueApps.Rows rows = ContinueApps.arrange(all, Collections.emptySet());
        assertEquals("h1", titles(rows.started));
        assertEquals("idea,y1,p1,y2", titles(rows.suggested));
    }

    @Test public void notStartedIsNotSomethingToContinue() {
        WatchNextItem next = new WatchNextItem(1, "next", null, "hot", "hot", null, null, 1, 0, 10, 1);
        assertEquals("", titles(ContinueApps.arrange(Collections.singletonList(next), Collections.emptySet()).started));
    }

    @Test public void switchedOffAppsLeaveBothRows() {
        ContinueApps.Rows rows = ContinueApps.arrange(all, Collections.singleton("hot"));
        assertEquals("", titles(rows.started));
        assertEquals("y1,p1,y2", titles(rows.suggested));
    }

    @Test public void saysWhatAnAppShares() {
        assertEquals("1 to continue", ContinueApps.status(all, "hot"));
        assertEquals("suggestions only", ContinueApps.status(all, "yt"));
        assertEquals("shares nothing yet", ContinueApps.status(all, "netflix"));
    }
}
