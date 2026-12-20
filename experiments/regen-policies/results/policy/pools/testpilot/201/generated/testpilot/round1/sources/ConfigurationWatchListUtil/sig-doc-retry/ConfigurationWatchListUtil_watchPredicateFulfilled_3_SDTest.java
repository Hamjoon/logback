package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_watchPredicateFulfilled_3_SDTest {

    /**
     * Simple concrete subclass that lets us control the result of {@code getWatchList()}.
     * The constructor of {@link ConfigurationWatchList} requires a {@link Context},
     * a file name and a refresh period – we can safely pass dummy values because the
     * overridden {@code getWatchList()} method is the only one used by the code under test.
     */
    private static class TestConfigurationWatchList extends ConfigurationWatchList {
        private final List<File> watchList;

        TestConfigurationWatchList(List<File> watchList) {
            // Dummy arguments – they are never consulted because we override getWatchList().
            super(Mockito.mock(Context.class), null, 0L);
            this.watchList = watchList;
        }

        @Override
        public List<File> getWatchList() {
            return watchList;
        }
    }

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
        ConfigurationWatchList emptyCwl = new TestConfigurationWatchList(Collections.emptyList());
        Mockito.when(ctxEmptyWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(emptyCwl);
        assertFalse("Predicate should be false when the watch list is empty",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxEmptyWatchList));

        // -------------------------------------------------
        // 3. Non‑empty watch list
        // -------------------------------------------------
        Context ctxNonEmptyWatchList = Mockito.mock(Context.class);
        ConfigurationWatchList nonEmptyCwl = new TestConfigurationWatchList(
                Collections.singletonList(new File("someFile.xml")));
        Mockito.when(ctxNonEmptyWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(nonEmptyCwl);
        assertTrue("Predicate should be true when the watch list contains entries",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxNonEmptyWatchList));
    }
}
