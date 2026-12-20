package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_SBTest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // Arrange: create mocks for Context and ConfigurationWatchList
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockCwl = mock(ConfigurationWatchList.class);

        // Act: invoke the method under test
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);

        // Assert: verify that Context.putObject was called once with the correct key and value
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockContext, times(1)).putObject(keyCaptor.capture(), valueCaptor.capture());

        assertEquals("The key used to store the watch list is incorrect",
                CoreConstants.CONFIGURATION_WATCH_LIST, keyCaptor.getValue());
        assertSame("The stored object should be the same ConfigurationWatchList instance passed in",
                mockCwl, valueCaptor.getValue());

        // Additionally, ensure no other interactions with the context occurred
        verifyNoMoreInteractions(mockContext);
    }
}
