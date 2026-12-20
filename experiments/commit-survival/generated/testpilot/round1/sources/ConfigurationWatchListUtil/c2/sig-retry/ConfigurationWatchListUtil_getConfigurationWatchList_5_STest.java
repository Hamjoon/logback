package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests for {@link ConfigurationWatchListUtil#getConfigurationWatchList(Context)}.
 */
public class ConfigurationWatchListUtil_getConfigurationWatchList_5_STest {

    @Test
    public void testGetConfigurationWatchList() {
        // ----- use a real Context implementation (ContextBase) -----
        ContextBase realContext = new ContextBase();

        // replace the default StatusManager with a Mockito spy so we can verify interactions
        StatusManager realStatusManager = realContext.getStatusManager();
        StatusManager statusManagerSpy = Mockito.spy(realStatusManager);
        realContext.setStatusManager(statusManagerSpy);

        // ----- first call: should create a new ConfigurationWatchList -----
        ConfigurationWatchList first = ConfigurationWatchListUtil.getConfigurationWatchList(realContext);
        assertNotNull("The returned ConfigurationWatchList should not be null", first);
        assertTrue("Returned object should be a ConfigurationWatchList", first instanceof ConfigurationWatchList);
        assertSame("The instance should be stored in the context map",
                first, realContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        // verify that an InfoStatus was added exactly once
        Mockito.verify(statusManagerSpy, Mockito.times(1)).add(argThat((Status s) ->
                s instanceof InfoStatus && "Created ConfigurationWatchList".equals(s.getMessage())));

        // ----- second call: should return the same instance without adding another status -----
        ConfigurationWatchList second = ConfigurationWatchListUtil.getConfigurationWatchList(realContext);
        assertSame("Subsequent calls should return the same ConfigurationWatchList instance", first, second);
        // No additional status should have been added
        Mockito.verify(statusManagerSpy, Mockito.times(1)).add(any(Status.class));

        // ----- null context handling -----
        assertNull("Calling with a null context should return null",
                ConfigurationWatchListUtil.getConfigurationWatchList(null));
    }
}
