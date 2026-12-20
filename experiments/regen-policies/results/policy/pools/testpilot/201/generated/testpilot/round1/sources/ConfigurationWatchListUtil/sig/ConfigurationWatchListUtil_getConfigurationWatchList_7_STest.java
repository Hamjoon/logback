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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class ConfigurationWatchListUtil_getConfigurationWatchList_7_STest {

    @Test
    public void testGetConfigurationWatchList() {
        // Arrange: mock Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);

        // First call: no ConfigurationWatchList present in the context
        Mockito.when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Act: obtain the watch list
        ConfigurationWatchList watchList1 = ConfigurationWatchListUtil.getConfigurationWatchList(context);

        // Assert: a non‑null watch list is created and stored in the context
        assertNotNull("The returned ConfigurationWatchList should not be null", watchList1);
        Mockito.verify(context).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, watchList1);

        // Assert: an InfoStatus about creation is added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(statusCaptor.capture());
        Status addedStatus = statusCaptor.getValue();
        assertTrue("The added status should be an InfoStatus", addedStatus instanceof InfoStatus);
        assertThat("InfoStatus message should mention creation",
                addedStatus.getMessage(), containsString("Created ConfigurationWatchList"));

        // Second call: the watch list is already present
        Mockito.when(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(watchList1);
        Mockito.reset(statusManager); // clear previous interactions

        ConfigurationWatchList watchList2 = ConfigurationWatchListUtil.getConfigurationWatchList(context);

        // Assert: the same instance is returned and no new status is added
        assertSame("Subsequent calls should return the same ConfigurationWatchList instance", watchList1, watchList2);
        Mockito.verifyZeroInteractions(statusManager);
    }
}
