package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Tests for {@link ConfigurationWatchListUtil#getConfigurationWatchList(Context)}.
 */
public class ConfigurationWatchListUtil_getConfigurationWatchList_5_STest {

    @Test
    public void testGetConfigurationWatchList() {
        // ----- set up a mock Context with a backing map -----
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Map<String, Object> backingMap = new HashMap<>();

        // getObject returns whatever is stored in the map
        Mockito.when(context.getObject(Mockito.anyString()))
                .thenAnswer(invocation -> backingMap.get(invocation.getArgument(0)));

        // putObject stores the value in the map
        Mockito.doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            backingMap.put(key, value);
            return null;
        }).when(context).putObject(Mockito.anyString(), any());

        // status manager is returned by the context
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- first call: should create a new ConfigurationWatchList -----
        ConfigurationWatchList first = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertNotNull("The returned ConfigurationWatchList should not be null", first);
        assertTrue("Returned object should be a ConfigurationWatchList", first instanceof ConfigurationWatchList);
        assertSame("The instance should be stored in the context map",
                first, backingMap.get(CoreConstants.CONFIGURATION_WATCH_LIST));

        // verify that an InfoStatus was added exactly once
        Mockito.verify(statusManager, Mockito.times(1)).add(argThat((Status s) ->
                s instanceof InfoStatus && "Created ConfigurationWatchList".equals(s.getMessage())));

        // ----- second call: should return the same instance without adding another status -----
        ConfigurationWatchList second = ConfigurationWatchListUtil.getConfigurationWatchList(context);
        assertSame("Subsequent calls should return the same ConfigurationWatchList instance", first, second);
        // No additional status should have been added
        Mockito.verify(statusManager, Mockito.times(1)).add(any(Status.class));

        // ----- null context handling -----
        assertNull("Calling with a null context should return null",
                ConfigurationWatchListUtil.getConfigurationWatchList(null));
    }
}
