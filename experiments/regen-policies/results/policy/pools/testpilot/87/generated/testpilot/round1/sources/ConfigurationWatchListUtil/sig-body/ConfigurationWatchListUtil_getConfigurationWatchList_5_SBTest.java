package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigurationWatchListUtil#getConfigurationWatchList(Context)}.
 */
public class ConfigurationWatchListUtil_getConfigurationWatchList_5_SBTest {

    @Test
    public void testGetConfigurationWatchList() {
        // Scenario 1: the context contains a ConfigurationWatchList under the expected key.
        Context contextWithList = Mockito.mock(Context.class);
        ConfigurationWatchList expectedWatchList = Mockito.mock(ConfigurationWatchList.class);
        Mockito.when(contextWithList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(expectedWatchList);

        ConfigurationWatchList actualWatchList = ConfigurationWatchListUtil.getConfigurationWatchList(contextWithList);
        assertSame("The returned watch list should be the same instance stored in the context",
                   expectedWatchList, actualWatchList);

        // Scenario 2: the context does not contain a watch list (null value).
        Context contextWithoutList = Mockito.mock(Context.class);
        Mockito.when(contextWithoutList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        ConfigurationWatchList nullWatchList = ConfigurationWatchListUtil.getConfigurationWatchList(contextWithoutList);
        assertNull("When the context returns null, the utility should also return null", nullWatchList);
    }
}
