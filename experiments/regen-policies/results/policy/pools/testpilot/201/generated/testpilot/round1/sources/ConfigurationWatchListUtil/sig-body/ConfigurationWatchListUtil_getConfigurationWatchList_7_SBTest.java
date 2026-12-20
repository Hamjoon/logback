package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_getConfigurationWatchList_7_SBTest {

    @Test
    public void testGetConfigurationWatchList() {
        // Arrange: create a mock Context and a mock ConfigurationWatchList
        Context mockContext = Mockito.mock(Context.class);
        ConfigurationWatchList mockWatchList = Mockito.mock(ConfigurationWatchList.class);

        // Stub getObject to first return the mock watch list, then return null
        Mockito.when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST))
               .thenReturn(mockWatchList, null);

        // Act: first call should retrieve the watch list
        ConfigurationWatchList result1 = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);
        // Act: second call should retrieve null (no watch list registered)
        ConfigurationWatchList result2 = ConfigurationWatchListUtil.getConfigurationWatchList(mockContext);

        // Assert: the first result is the same instance we stubbed
        assertSame("The returned ConfigurationWatchList should be the stubbed instance", mockWatchList, result1);
        // Assert: the second result is null when the context does not contain the key
        assertNull("When the context does not contain a ConfigurationWatchList, the method should return null", result2);

        // Verify that getObject was called exactly twice with the correct key
        Mockito.verify(mockContext, Mockito.times(2)).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
    }
}
