package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigurationWatchListUtil_getConfigurationWatchList_5_STest {

    @Test
    public void testGetConfigurationWatchList() {
        // Arrange: a real ContextBase with a mocked StatusManager
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        // Act: first invocation – should create a new ConfigurationWatchList
        ConfigurationWatchList first = ConfigurationWatchListUtil.getConfigurationWatchList(context);

        // Assert: a non‑null watch list is returned and stored in the context
        assertNotNull("The returned ConfigurationWatchList should not be null", first);
        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The watch list stored in the context should be the same instance returned", first, stored);

        // Verify that an InfoStatus was added to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(Mockito.argThat(
                (Status s) -> s instanceof InfoStatus &&
                             ((InfoStatus) s).getMessage().contains("Created new ConfigurationWatchList")
        ));

        // Act: second invocation – should return the same instance without creating a new one
        ConfigurationWatchList second = ConfigurationWatchListUtil.getConfigurationWatchList(context);

        // Assert: the same instance is returned
        assertSame("Subsequent calls should return the same ConfigurationWatchList instance", first, second);

        // Verify that no additional status was added on the second call
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(Mockito.any(Status.class));
    }
}
