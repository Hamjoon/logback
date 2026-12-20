package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationWatchListUtil#addToWatchList(ContextBase, URL)}.
 */
public class ConfigurationWatchListUtil_addToWatchList_5_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Use a real ContextBase but replace its StatusManager with a mock so we can verify
        // the status messages that the utility method emits.
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        // A sample URL to be added to the watch list.
        URL testUrl = new URL("file:/tmp/test-config.xml");

        // ----- act -----------------------------------------------------------
        ConfigurationWatchListUtil.addToWatchList(context, testUrl);

        // ----- assert --------------------------------------------------------
        // 1. A ConfigurationWatchList must have been created and stored in the context.
        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be stored in the context", stored);
        assertTrue("Stored object must be a ConfigurationWatchList",
                stored instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) stored;

        // 2. The watch list must contain the URL we added.
        // Use reflection to obtain the internal URL list (works regardless of the
        // public API version of ConfigurationWatchList).
        Field urlListField = watchList.getClass().getDeclaredField("urlList");
        urlListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<URL> urlList = (List<URL>) urlListField.get(watchList);
        assertThat("Watch list should contain the test URL", urlList, hasItem(testUrl));

        // 3. An InfoStatus describing the addition must have been sent to the StatusManager.
        Mockito.verify(mockStatusManager, Mockito.times(1))
                .addStatus(Mockito.argThat((Status status) ->
                        status instanceof InfoStatus &&
                        status.getMessage() != null &&
                        status.getMessage().contains(testUrl.toString())));
    }
}
