package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange – create mocks
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        ConfigurationWatchList watchList = Mockito.mock(ConfigurationWatchList.class);

        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        Mockito.when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(watchList);

        String testMessage = "test info message";

        // Act – invoke the method under test
        ConfigurationWatchListUtil.addInfo(context, testMessage);

        // Assert – a InfoStatus with the correct message was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue("Status should be an InfoStatus", capturedStatus instanceof InfoStatus);
        assertEquals("Message stored in Status must match", testMessage, capturedStatus.getMessage());

        // Assert – the ConfigurationWatchList (if present) was queried from the context
        Mockito.verify(context).getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        // The current Logback implementation does **not** forward the message to the
        // ConfigurationWatchList, therefore we only verify that no unexpected interactions
        // occurred on the watch list mock.
        Mockito.verifyNoInteractions(watchList);

        // Verify no other interactions occurred on the StatusManager mock
        Mockito.verifyNoMoreInteractions(statusManager);

        // Additional sanity check – passing a null context must not throw an exception
        // (and must simply be a no‑op)
        ConfigurationWatchListUtil.addInfo(null, "should be ignored");
    }
}
