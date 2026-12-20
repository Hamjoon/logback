package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_SBTest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // Arrange: create mocks for Context and ConfigurationWatchList
        Context mockContext = Mockito.mock(Context.class);
        ConfigurationWatchList mockCwl = Mockito.mock(ConfigurationWatchList.class);

        // Act: invoke the method under test
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);

        // Assert: verify that the context received the correct putObject call
        Mockito.verify(mockContext).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);
        // Ensure no other interactions with the mock context
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
