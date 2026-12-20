package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationWatchListUtil#watchPredicateFulfilled(Context)}.
 */
public class ConfigurationWatchListUtil_watchPredicateFulfilled_3_SBTest {

    @Test
    public void testWatchPredicateFulfilled() {
        // ----- Scenario 1: No ConfigurationWatchList attached to the context -----
        Context ctxWithoutCwl = Mockito.mock(Context.class);
        // The util looks up the watch list via the constant key; return null to simulate absence.
        Mockito.when(ctxWithoutCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        boolean resultWhenMissing = ConfigurationWatchListUtil.watchPredicateFulfilled(ctxWithoutCwl);
        assertFalse("When no ConfigurationWatchList is present the predicate should be false", resultWhenMissing);

        // ----- Scenario 2: ConfigurationWatchList present and its predicate returns true -----
        Context ctxWithCwl = Mockito.mock(Context.class);
        ConfigurationWatchList mockCwl = Mockito.mock(ConfigurationWatchList.class);
        // Simulate the context returning the mock watch list.
        Mockito.when(ctxWithCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockCwl);
        // Simulate the watch list reporting that its predicate is fulfilled.
        Mockito.when(mockCwl.watchPredicateFulfilled()).thenReturn(true);

        boolean resultWhenFulfilled = ConfigurationWatchListUtil.watchPredicateFulfilled(ctxWithCwl);
        assertTrue("When the ConfigurationWatchList predicate is fulfilled the method should return true", resultWhenFulfilled);

        // Verify that the watch list's method was indeed invoked.
        Mockito.verify(mockCwl, Mockito.times(1)).watchPredicateFulfilled();
    }
}
