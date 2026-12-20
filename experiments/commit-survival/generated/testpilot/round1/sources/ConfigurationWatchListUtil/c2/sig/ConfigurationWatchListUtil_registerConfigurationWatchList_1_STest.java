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

        // The watch list must be added as a status listener
        Mockito.verify(mockStatusManager).add(mockCwl);

        // An informational status about the registration must also be added
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        // Two status objects are expected: the watch list itself and the InfoStatus
        Mockito.verify(mockStatusManager, Mockito.times(2)).add(statusCaptor.capture());

        boolean infoStatusFound = statusCaptor.getAllValues().stream()
                .anyMatch(s -> s instanceof InfoStatus && s.getMessage().contains("Registering configuration watch list"));

        assertTrue("An InfoStatus announcing the registration should be added to the StatusManager", infoStatusFound);
    }
}
