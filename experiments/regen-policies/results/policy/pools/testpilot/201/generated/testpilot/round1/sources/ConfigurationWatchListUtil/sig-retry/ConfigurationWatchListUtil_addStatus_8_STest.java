package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addStatus_8_STest {

    @Test
    public void testAddStatus() {
        // Arrange – create mocks for the collaborators
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        ConfigurationWatchList mockWatchList = Mockito.mock(ConfigurationWatchList.class);
        Status testStatus = new InfoStatus("test message", null);

        // Stub the context to return the mocked StatusManager and ConfigurationWatchList
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);

        // Act – invoke the method under test
        ConfigurationWatchListUtil.addStatus(mockContext, testStatus);

        // Assert – verify that the status was added to both the StatusManager and the watch list
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(testStatus);
        // ConfigurationWatchList implements StatusListener, whose method is addStatusEvent(Status)
        Mockito.verify(mockWatchList, Mockito.times(1)).addStatusEvent(testStatus);

        // Additional check: calling the method with a null context must not throw an exception
        try {
            ConfigurationWatchListUtil.addStatus(null, testStatus);
        } catch (Exception e) {
            fail("addStatus should not throw when context is null, but threw: " + e);
        }
    }
}
