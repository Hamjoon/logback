package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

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
        // 4. (Optional) Verify that a StatusManager exists.
        //    The current Logback implementation does not guarantee that
        //    an InfoStatus is added here, so we only check that the manager
        //    is non‑null.
        // ------------------------------------------------------------
        assertNotNull("StatusManager should be present in the context", context.getStatusManager());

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
        // 6. (Optional) Verify that the StatusManager still exists.
        // ------------------------------------------------------------
        assertNotNull("StatusManager should still be present after the second call", context.getStatusManager());
    }
}
