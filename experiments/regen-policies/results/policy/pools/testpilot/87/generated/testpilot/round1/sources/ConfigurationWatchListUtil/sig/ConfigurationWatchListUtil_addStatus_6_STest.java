package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_addStatus_6_STest {

    @Test
    public void testAddStatus() {
        // Arrange: create mocks for Context, StatusManager and ConfigurationWatchList
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        ConfigurationWatchList watchList = Mockito.mock(ConfigurationWatchList.class);

        // The status we will add
        Status status = new InfoStatus("test message", null);

        // Stub the context to return the mocked collaborators
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        Mockito.when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(watchList);

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addStatus(context, status);

        // Assert: verify that the status was added to both the StatusManager and the watch list
        Mockito.verify(statusManager).add(status);
        Mockito.verify(watchList).addStatus(status);
    }
}
