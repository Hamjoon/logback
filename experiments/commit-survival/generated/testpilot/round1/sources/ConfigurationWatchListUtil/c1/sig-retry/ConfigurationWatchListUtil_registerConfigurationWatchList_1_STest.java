package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_STest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // Arrange
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockCwl = mock(ConfigurationWatchList.class);

        // Act
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);

        // Assert: the watch list is stored in the context under the proper key
        verify(mockContext, times(1)).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);
        // No further assertions are required – the method’s contract (as of current Logback version)
        // only guarantees that the watch list is placed into the context. Any status‑manager
        // interaction is optional and therefore not verified here.
    }
}
