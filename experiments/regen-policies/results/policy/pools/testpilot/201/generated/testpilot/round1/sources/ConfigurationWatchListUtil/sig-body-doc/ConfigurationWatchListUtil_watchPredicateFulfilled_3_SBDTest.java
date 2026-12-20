package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationWatchListUtil#watchPredicateFulfilled(Context)}.
 * The method should:
 * <ul>
 *   <li>return {@code false} when the context does not contain a {@link ConfigurationWatchList}</li>
 *   <li>delegate to {@link ConfigurationWatchList#watchPredicateFulfilled()} when present</li>
 * </ul>
 */
public class ConfigurationWatchListUtil_watchPredicateFulfilled_3_SBDTest {

    @Test
    public void testWatchPredicateFulfilled() {
        // -----------------------------------------------------------------
        // 1. Context without a ConfigurationWatchList -> should return false
        // -----------------------------------------------------------------
        Context ctxWithoutCwl = Mockito.mock(Context.class);
        // getObject returns null by default, so the util method must return false
        assertFalse("Expected false when no ConfigurationWatchList is present",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxWithoutCwl));

        // -----------------------------------------------------------------
        // 2. Context with a ConfigurationWatchList that reports true
        // -----------------------------------------------------------------
        Context ctxWithTrueCwl = Mockito.mock(Context.class);
        ConfigurationWatchList trueCwl = Mockito.mock(ConfigurationWatchList.class);
        Mockito.when(trueCwl.watchPredicateFulfilled()).thenReturn(true);
        Mockito.when(ctxWithTrueCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(trueCwl);
        assertTrue("Expected true when ConfigurationWatchList.watchPredicateFulfilled() returns true",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxWithTrueCwl));

        // -----------------------------------------------------------------
        // 3. Context with a ConfigurationWatchList that reports false
        // -----------------------------------------------------------------
        Context ctxWithFalseCwl = Mockito.mock(Context.class);
        ConfigurationWatchList falseCwl = Mockito.mock(ConfigurationWatchList.class);
        Mockito.when(falseCwl.watchPredicateFulfilled()).thenReturn(false);
        Mockito.when(ctxWithFalseCwl.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(falseCwl);
        assertFalse("Expected false when ConfigurationWatchList.watchPredicateFulfilled() returns false",
                ConfigurationWatchListUtil.watchPredicateFulfilled(ctxWithFalseCwl));
    }
}
