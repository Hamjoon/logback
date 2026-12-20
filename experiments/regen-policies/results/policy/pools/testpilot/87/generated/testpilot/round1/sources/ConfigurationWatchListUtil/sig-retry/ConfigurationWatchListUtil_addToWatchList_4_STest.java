package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtil_addToWatchList_4_STest {

    @Test
    public void testAddToWatchList() throws Exception {
        // Arrange: a real ContextBase (which implements Context) and a test URL
        ContextBase context = new ContextBase();
        URL testUrl = new URL("file:/tmp/test.xml");

        // Act: invoke the method under test
        ConfigurationWatchListUtil.addToWatchList(context, testUrl);

        // Assert 1: a ConfigurationWatchList should have been created and stored in the context
        Object watchListObj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be present in the context", watchListObj);
        assertTrue("Object stored under CONFIGURATION_WATCH_LIST must be a ConfigurationWatchList",
                watchListObj instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) watchListObj;

        // Assert 2: the watch list must contain the URL we added
        // The method name for retrieving a copy of the URL list has changed across Logback versions.
        // Use reflection to stay compatible with both older and newer releases.
        List<URL> urlList = retrieveUrlListViaReflection(watchList);
        assertThat("Watch list should contain the supplied URL", urlList, hasItem(testUrl));

        // Assert 3: an InfoStatus describing the addition should have been recorded
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertThat("At least one status should have been recorded", statusList, not(empty()));

        // Find an InfoStatus whose message mentions the URL
        boolean hasInfoForUrl = statusList.stream()
                .anyMatch(s -> s instanceof InfoStatus && s.getMessage().contains(testUrl.toString()));
        assertTrue("An InfoStatus containing the URL should be present", hasInfoForUrl);
    }

    /**
     * Retrieves the list of URLs from a {@link ConfigurationWatchList} using reflection.
     * This works regardless of whether the underlying Logback version exposes the method
     * {@code getCopyOfURLList()} or {@code getCopyOfUrlList()}.
     *
     * @param watchList the watch list instance
     * @return a mutable copy of the URL list
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<URL> retrieveUrlListViaReflection(ConfigurationWatchList watchList) throws Exception {
        // Try the newer method name first
        try {
            Method m = watchList.getClass().getMethod("getCopyOfURLList");
            return (List<URL>) m.invoke(watchList);
        } catch (NoSuchMethodException ignored) {
            // Fall back to the older method name
            Method m = watchList.getClass().getMethod("getCopyOfUrlList");
            return (List<URL>) m.invoke(watchList);
        }
    }
}
