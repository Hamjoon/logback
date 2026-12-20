package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_STest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // Arrange: a real ContextBase gives us a concrete implementation of Context
        ContextBase context = new ContextBase();

        // Ensure a StatusManager is present – without it the method under test does not
        // add any Status objects, causing the original test to fail.
        context.setStatusManager(new BasicStatusManager());

        // Ensure the context does not already contain a ConfigurationWatchList
        assertNull(context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST));

        // The URL we will set as the main watch URL
        URL testUrl = new URL("file:/tmp/test.xml");

        // Act: invoke the method under test
        ConfigurationWatchListUtil.setMainWatchURL(context, testUrl);

        // Assert: a ConfigurationWatchList should now be stored in the context
        Object stored = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be stored in the context", stored);
        assertTrue("Stored object must be a ConfigurationWatchList", stored instanceof ConfigurationWatchList);
        ConfigurationWatchList watchList = (ConfigurationWatchList) stored;

        // The main URL of the watch list must be the one we supplied
        assertEquals("Main watch URL should be set to the supplied URL", testUrl, watchList.getMainURL());

        // The StatusManager should contain an InfoStatus about the operation
        StatusManager sm = context.getStatusManager();
        assertNotNull("StatusManager must be present", sm);
        List<Status> statusList = sm.getCopyOfStatusList();
        assertFalse("Status list should not be empty", statusList.isEmpty());

        // Find an InfoStatus that mentions the URL we set
        boolean foundInfo = false;
        for (Status s : statusList) {
            if (s instanceof InfoStatus && s.getMessage().contains(testUrl.toString())) {
                foundInfo = true;
                break;
            }
        }
        assertTrue("An InfoStatus containing the URL should have been added", foundInfo);
    }
}
