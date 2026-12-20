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
        // ----- Scenario 1: context contains a ConfigurationWatchList instance -----
        // Create a mock ConfigurationWatchList
        ConfigurationWatchList expectedWatchList = Mockito.mock(ConfigurationWatchList.class);
        // Mock the Context and stub getObject to return the expected watch list
        Context contextWithWatchList = Mockito.mock(Context.class);
        Mockito.when(contextWithWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(expectedWatchList);

        // Invoke the utility method
        ConfigurationWatchList actualWatchList = ConfigurationWatchListUtil.getConfigurationWatchList(contextWithWatchList);

        // Verify that the returned object is exactly the one we put into the context
        assertSame("The returned ConfigurationWatchList should be the same instance stored in the context",
                   expectedWatchList, actualWatchList);
        // Verify that the context was queried with the correct key
        Mockito.verify(contextWithWatchList).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);

        // ----- Scenario 2: context does NOT contain a ConfigurationWatchList (null) -----
        Context contextWithoutWatchList = Mockito.mock(Context.class);
        Mockito.when(contextWithoutWatchList.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(null);

        ConfigurationWatchList nullWatchList = ConfigurationWatchListUtil.getConfigurationWatchList(contextWithoutWatchList);

        // The method should simply return null when the context does not have the object
        assertNull("When the context does not contain a ConfigurationWatchList, the method should return null",
                   nullWatchList);
        Mockito.verify(contextWithoutWatchList).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }
}
