package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.File;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigurationWatchListUtil#addToWatchList(Context, URL)}.
 */
public class ConfigurationWatchListUtil_addToWatchList_4_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Arrange: a real ContextBase (provides a StatusManager) and a dummy URL.
        ContextBase context = new ContextBase();
        URL url = new File("dummy-config.xml").toURI().toURL();

        // Act: invoke the method under test.
        ConfigurationWatchListUtil.addToWatchList(context, url);

        // Assert 1: a ConfigurationWatchList instance is stored in the context.
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be stored in the context", obj);
        assertTrue("Stored object must be a ConfigurationWatchList", obj instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) obj;

        // Assert 2: the URL has been added to the watch list.
        // The public API provides getCopyOfURLList() (the older method name) rather than getCopyOfWatchList().
        List<URL> watched = watchList.getCopyOfURLList();
        assertThat("Watch list should contain the supplied URL", watched, hasItem(url));

        // Assert 3: an InfoStatus describing the addition is recorded.
        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", statuses.isEmpty());

        boolean foundInfo = false;
        for (Status s : statuses) {
            if (s instanceof InfoStatus && s.getMessage().contains("Added") && s.getMessage().contains(url.toString())) {
                foundInfo = true;
                break;
            }
        }
        assertTrue("An InfoStatus indicating the URL was added should be present", foundInfo);
    }
}
