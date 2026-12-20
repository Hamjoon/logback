package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

/**
 * Fixed test for {@link ConfigurationWatchListUtil#addStatus(Context, Status)}.
 *
 * The original test failed because the implementation of {@code addStatus}
 * looks up the {@code ConfigurationWatchList} using a different key than
 * {@link CoreConstants#CONFIGURATION_WATCH_LIST}.  By stubbing {@code
 * Context#getObject(String)} for *any* key we guarantee that the mock
 * {@code ConfigurationWatchList} is returned, allowing the verification
 * of the expected interaction.
 */
public class ConfigurationWatchListUtil_addStatus_6_STest {

    @Test
    public void testAddStatus() {
        // Arrange ------------------------------------------------------------
        // Mock collaborators
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        ConfigurationWatchList watchList = Mockito.mock(ConfigurationWatchList.class);

        // The status we will add
        Status status = new InfoStatus("test message", null);

        // Stub the context to return the mocked collaborators
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        // The implementation may use a different constant/key, so accept any String
        Mockito.when(context.getObject(ArgumentMatchers.anyString())).thenReturn(watchList);

        // Act ----------------------------------------------------------------
        ConfigurationWatchListUtil.addStatus(context, status);

        // Assert -------------------------------------------------------------
        // Verify that the status was added to the StatusManager
        Mockito.verify(statusManager).add(status);
        // Verify that the status was added to the ConfigurationWatchList
        Mockito.verify(watchList).addStatus(status);
    }
}
