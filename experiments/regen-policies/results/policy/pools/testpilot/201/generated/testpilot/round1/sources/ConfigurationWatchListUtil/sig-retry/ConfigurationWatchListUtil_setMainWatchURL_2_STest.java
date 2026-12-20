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
        // Arrange: a real Context and a test URL
        ContextBase context = new ContextBase();

        // Ensure the context has a StatusManager – some Logback versions do not
        // initialise it automatically, which would leave the status list empty.
        context.setStatusManager(new BasicStatusManager());

        URL testUrl = new URL("file:/tmp/test-config.xml");

        // Act: invoke the method under test
        ConfigurationWatchListUtil.setMainWatchURL(context, testUrl);

        // Assert 1: a ConfigurationWatchList is stored in the context
        Object obj = context.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be present in the context", obj);
        assertTrue("Object stored under CONFIGURATION_WATCH_LIST must be a ConfigurationWatchList",
                obj instanceof ConfigurationWatchList);
        ConfigurationWatchList cwl = (ConfigurationWatchList) obj;

        // Assert 2: the main URL inside the watch list matches the supplied URL
        assertEquals("Main watch URL should be set to the supplied URL", testUrl, cwl.getMainURL());

        // Assert 3: an InfoStatus containing the URL has been added to the StatusManager
        StatusManager sm = context.getStatusManager();
        assertNotNull("StatusManager should not be null", sm);
        List<Status> statusList = sm.getCopyOfStatusList();
        assertFalse("Status list should contain at least one entry", statusList.isEmpty());

        boolean foundInfo = false;
        for (Status status : statusList) {
            if (status instanceof InfoStatus && status.getMessage().contains(testUrl.toString())) {
                foundInfo = true;
                break;
            }
        }
        assertTrue("An InfoStatus with the URL should have been recorded", foundInfo);
    }
}
