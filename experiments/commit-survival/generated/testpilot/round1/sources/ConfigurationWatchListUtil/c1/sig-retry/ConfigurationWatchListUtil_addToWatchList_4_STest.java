package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.net.URL;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_addToWatchList_4_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Arrange
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockWatchList = mock(ConfigurationWatchList.class);
        StatusManager mockStatusManager = mock(StatusManager.class);

        // The context should return the mocked watch list and status manager
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockWatchList);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Use a deterministic URL
        URL testUrl = new URL("file:/tmp/test.xml");

        // Act
        ConfigurationWatchListUtil.addToWatchList(mockContext, testUrl);

        // Assert that the URL was added to the watch list
        verify(mockWatchList, times(1)).addToWatchList(testUrl);

        // Capture the status that was added to the status manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        // It should be an InfoStatus containing the URL string
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertThat(capturedStatus.getMessage(), containsString(testUrl.toString()));
        // The status should be associated with the same context we passed in
        assertSame(mockContext, capturedStatus.getOrigin());
    }
}
