package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_getConfigurationWatchList_5_SBTest {

    @Test
    public void testGetConfigurationWatchList() {
        // Scenario 1: Context returns a proper ConfigurationWatchList instance
        Context ctxWithWatchList = Mockito.mock(Context.class);
        ConfigurationWatchList expectedWatchList = Mockito.mock(ConfigurationWatchList.class);
        Mockito.when(ctxWithWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(expectedWatchList);

        ConfigurationWatchList actualWatchList = ConfigurationWatchListUtil.getConfigurationWatchList(ctxWithWatchList);
        assertSame("The returned watch list should be the same instance stored in the context",
                   expectedWatchList, actualWatchList);

        // Scenario 2: Context returns null for the watch list key
        Context ctxWithNull = Mockito.mock(Context.class);
        Mockito.when(ctxWithNull.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        assertNull("When the context does not contain a watch list, the method should return null",
                   ConfigurationWatchListUtil.getConfigurationWatchList(ctxWithNull));

        // Scenario 3: Context returns an object of an unexpected type, causing a ClassCastException
        Context ctxWithWrongType = Mockito.mock(Context.class);
        Mockito.when(ctxWithWrongType.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(new Object());

        try {
            ConfigurationWatchListUtil.getConfigurationWatchList(ctxWithWrongType);
            fail("Expected a ClassCastException when the stored object is not a ConfigurationWatchList");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
