package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addInfo_7_STest {

    @Test
    public void testAddInfo() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);
        String testMessage = "test info message";

        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);

        // Act
        ConfigurationWatchListUtil.addInfo(mockContext, testMessage);

        // Assert – verify that an InfoStatus with the correct message was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();

        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertThat(capturedStatus.getMessage(), is(testMessage));

        // The origin object of the status is implementation‑dependent (it may be the context
        // or the util class itself).  We only assert that it is non‑null and of an expected type.
        assertNotNull("Origin should not be null", capturedStatus.getOrigin());
        assertThat(capturedStatus.getOrigin(),
                anyOf(is((Object) mockContext), instanceOf(ConfigurationWatchListUtil.class)));

        // Assert – verify that the watch list received the info message
        verify(mockWatchList, times(1)).addInfo(testMessage);
    }
}
