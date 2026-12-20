package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_STest {

    @Test
    public void testRegisterConfigurationWatchList() {
        // Arrange: mock the Context, its StatusManager and a non‑empty ConfigurationWatchList
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        ConfigurationWatchList mockCwl = Mockito.mock(ConfigurationWatchList.class);
        // ConfigurationWatchList does not have isWatchListEmpty(); use isEmpty()
        Mockito.when(mockCwl.isEmpty()).thenReturn(false);
        // give a deterministic toString() so we can assert on the message content
        Mockito.when(mockCwl.toString()).thenReturn("MockCWL");

        // Act: invoke the method under test
        ConfigurationWatchListUtil.registerConfigurationWatchList(mockContext, mockCwl);

        // Assert 1: the ConfigurationWatchList is stored in the Context under the proper key
        Mockito.verify(mockContext).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, mockCwl);

        // Assert 2: an InfoStatus containing the CWL description is added to the StatusManager
        Mockito.verify(mockStatusManager).add(Mockito.<Status>argThat(status ->
                status instanceof InfoStatus &&
                status.getMessage() != null &&
                status.getMessage().contains("MockCWL")
        ));
    }
}
