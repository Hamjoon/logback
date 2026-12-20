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

public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_STest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // Arrange
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ConfigurationWatchList mockCwl = mock(ConfigurationWatchList.class);

        // Act
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);

        // Assert: the watch list is stored in the context under the proper key
        verify(mockContext, times(1)).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);

        // Assert: an InfoStatus is added to the status manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus, instanceOf(InfoStatus.class));
        assertThat(capturedStatus.getMessage(), containsString("Registering configuration watch list"));
        assertSame(mockContext, capturedStatus.getOrigin());
    }
}
