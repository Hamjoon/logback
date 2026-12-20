package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_watchPredicateFulfilled_3_SDTest {

    @Test
    public void testWatchPredicateFulfilled() {
        // -------------------------------------------------
        // 1. No ConfigurationWatchList attached to the context
        // -------------------------------------------------
        Context ctxNoWatchList = Mockito.mock(Context.class);
        Mockito.when(ctxNoWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);
        assertFalse("Predicate should be false when no watch list is present",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxNoWatchList));

        // -------------------------------------------------
        // 2. Empty watch list
        // -------------------------------------------------
        Context ctxEmptyWatchList = Mockito.mock(Context.class);
        ConfigurationWatchList emptyCwl = Mockito.mock(ConfigurationWatchList.class);
        Mockito.when(emptyCwl.getWatchList()).thenReturn(Collections.emptyList());
        Mockito.when(ctxEmptyWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(emptyCwl);
        assertFalse("Predicate should be false when the watch list is empty",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxEmptyWatchList));

        // -------------------------------------------------
        // 3. Non‑empty watch list
        // -------------------------------------------------
        Context ctxNonEmptyWatchList = Mockito.mock(Context.class);
        ConfigurationWatchList nonEmptyCwl = Mockito.mock(ConfigurationWatchList.class);
        Mockito.when(nonEmptyCwl.getWatchList())
               .thenReturn(Collections.singletonList("someFile.xml"));
        Mockito.when(ctxNonEmptyWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(nonEmptyCwl);
        assertTrue("Predicate should be true when the watch list contains entries",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxNonEmptyWatchList));
    }
}
