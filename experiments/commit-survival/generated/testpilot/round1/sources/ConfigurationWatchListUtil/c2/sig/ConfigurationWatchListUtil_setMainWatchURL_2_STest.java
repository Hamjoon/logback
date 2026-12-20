package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_STest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a fresh Context (real implementation) and a URL.
        // ------------------------------------------------------------
        Context context = new ContextBase();
        URL firstUrl = new URL("file:/tmp/first.xml");

        // ------------------------------------------------------------
        // 2. Call the method when no ConfigurationWatchList is present.
        // ------------------------------------------------------------
        ConfigurationWatchListUtil.setMainWatchURL(context, firstUrl);

        // ------------------------------------------------------------
        // 3. Verify that a ConfigurationWatchList was created and that
        //    its main URL is the one we supplied.
        // ------------------------------------------------------------
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should have been stored in the context", obj);
        assertTrue("Stored object must be a ConfigurationWatchList", obj instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) obj;
        assertEquals("Main URL should be the one passed to setMainWatchURL", firstUrl, watchList.getMainURL());

        // ------------------------------------------------------------
        // 4. Verify that an InfoStatus was added to the StatusManager.
        // ------------------------------------------------------------
        StatusManager sm = context.getStatusManager();
        List<Status> statuses = sm.getCopyOfStatusList();
        assertThat("At least one status should have been recorded", statuses, hasSize(greaterThanOrEqualTo(1)));
        Status firstStatus = statuses.get(0);
        assertTrue("First status should be an InfoStatus", firstStatus instanceof InfoStatus);
        assertThat(firstStatus.getMessage(), containsString("Setting main watch URL"));

        // ------------------------------------------------------------
        // 5. Call the method again with a different URL – the same
        //    ConfigurationWatchList instance must be reused and its
        //    main URL updated.
        // ------------------------------------------------------------
        URL secondUrl = new URL("file:/tmp/second.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context, secondUrl);

        // The watch list object must be the same instance.
        Object objAfterSecondCall = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The same ConfigurationWatchList instance should be reused", watchList, objAfterSecondCall);
        // Its main URL must now be the second URL.
        assertEquals("Main URL should be updated to the second URL", secondUrl, watchList.getMainURL());

        // ------------------------------------------------------------
        // 6. Verify that a second InfoStatus was added.
        // ------------------------------------------------------------
        List<Status> statusesAfterSecond = sm.getCopyOfStatusList();
        assertThat("Two status entries should now be present", statusesAfterSecond, hasSize(greaterThanOrEqualTo(2)));
        Status secondStatus = statusesAfterSecond.get(1);
        assertTrue("Second status should be an InfoStatus", secondStatus instanceof InfoStatus);
        assertThat(secondStatus.getMessage(), containsString("Setting main watch URL"));
    }
}
