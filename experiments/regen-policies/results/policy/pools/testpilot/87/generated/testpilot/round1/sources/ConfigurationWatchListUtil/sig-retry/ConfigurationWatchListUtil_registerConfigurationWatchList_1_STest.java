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

import java.net.URL;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link ConfigurationWatchListUtil#registerConfigurationWatchList(Context, ConfigurationWatchList)}.
 */
public class ConfigurationWatchListUtil_registerConfigurationWatchList_1_STest {

    @Test
    public void testRegisterConfigurationWatchList() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Mock ConfigurationWatchList with a predictable main URL
        ConfigurationWatchList cwl = Mockito.mock(ConfigurationWatchList.class);
        String expectedUrl = "file:/tmp/logback-test.xml";
        URL expectedURL = new URL(expectedUrl);
        Mockito.when(cwl.getMainURL()).thenReturn(expectedURL);

        // ----- act -----------------------------------------------------------
        ConfigurationWatchListUtil.registerConfigurationWatchList(context, cwl);

        // ----- assert ---------------------------------------------------------
        // Verify that the watch list is stored in the context under the proper key
        Mockito.verify(context).putObject(CoreConstants.CONFIGURATION_WATCH_LIST, cwl);

        // Capture the Status that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager).add(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();

        // The status must be an InfoStatus
        assertTrue("Expected an InfoStatus", capturedStatus instanceof InfoStatus);

        // Its message should contain the expected URL and the registration text
        assertThat(capturedStatus.getMessage(), containsString("Registering configuration watch list"));
        assertThat(capturedStatus.getMessage(), containsString(expectedUrl));
    }
}
