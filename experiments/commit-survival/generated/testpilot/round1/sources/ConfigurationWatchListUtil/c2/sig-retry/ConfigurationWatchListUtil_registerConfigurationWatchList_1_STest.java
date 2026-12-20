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

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConfigurationWatchListUtil#registerConfigurationWatchList(Context, ConfigurationWatchList)}.
 */
public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_STest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock a ConfigurationWatchList instance
        ConfigurationWatchList mockCwl = Mockito.mock(ConfigurationWatchList.class);

        // ----- act -----------------------------------------------------------
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);

        // ----- assert --------------------------------------------------------
        // The watch list must be stored in the context under the proper key
        Mockito.verify(mockContext).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);

        // The method should add status objects to the StatusManager.
        // Capture all Status objects that were added.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        // At least one status (the InfoStatus) is expected.
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce()).add(statusCaptor.capture());

        // Verify that an InfoStatus announcing the registration was added.
        boolean infoStatusFound = statusCaptor.getAllValues().stream()
                .anyMatch(s -> s instanceof InfoStatus && s.getMessage().contains("Registering configuration watch list"));

        assertTrue("An InfoStatus announcing the registration should be added to the StatusManager", infoStatusFound);
    }
}
