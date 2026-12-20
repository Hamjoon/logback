package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_SBTest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // -----------------------------------------------------------------
        // 1. Context without an existing ConfigurationWatchList
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // sanity: there should be no watch list yet
        assertNull(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        URL firstUrl = new URL("file:/tmp/first.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context, firstUrl);

        // after the call a ConfigurationWatchList must have been created
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be stored in the context", obj);
        assertTrue("Stored object must be a ConfigurationWatchList", obj instanceof ConfigurationWatchList);
        ConfigurationWatchList cwl = (ConfigurationWatchList) obj;

        // the main URL must be the one we passed
        assertEquals("Main URL should be set to the supplied URL", firstUrl, cwl.getMainURL());

        // the watch list should be empty because we never added any extra URLs
        assertTrue("Watch list should be empty after initial creation", cwl.getCopyOfURLList().isEmpty());

        // -----------------------------------------------------------------
        // 2. Context already contains a ConfigurationWatchList
        // -----------------------------------------------------------------
        // add a dummy URL to the existing watch list to be able to detect a clear()
        URL dummyUrl = new URL("file:/tmp/dummy.xml");
        cwl.addToWatchList(dummyUrl);
        assertFalse("Watch list should contain the dummy URL before reset", cwl.getCopyOfURLList().isEmpty());

        URL secondUrl = new URL("file:/tmp/second.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context, secondUrl);

        // the same ConfigurationWatchList instance must still be stored
        Object objAfter = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertSame("The same ConfigurationWatchList instance must be reused", cwl, objAfter);

        // clear() should have removed the previously added dummy URL
        assertTrue("Watch list must be cleared before setting new main URL", cwl.getCopyOfURLList().isEmpty());

        // main URL must now be the second one
        assertEquals("Main URL should be updated to the new supplied URL", secondUrl, cwl.getMainURL());
    }
}
