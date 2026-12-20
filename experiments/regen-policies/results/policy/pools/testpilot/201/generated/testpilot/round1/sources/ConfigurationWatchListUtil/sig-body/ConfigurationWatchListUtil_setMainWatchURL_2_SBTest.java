package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_SBTest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // ------------------------------------------------------------
        // Scenario 1 – the Context does NOT already contain a
        // ConfigurationWatchList. The util must create one, store it in the
        // context and set the supplied URL as the main URL.
        // ------------------------------------------------------------
        ContextBase context1 = new ContextBase();
        // Use a mock StatusManager to keep the test quiet.
        StatusManager mockStatusManager1 = mock(StatusManager.class);
        context1.setStatusManager(mockStatusManager1);

        URL url = new URL("file:/tmp/config.xml");

        // invoke the method under test
        ConfigurationWatchListUtil.setMainWatchURL(context1, url);

        // retrieve the watch list that the util should have registered
        Object stored = context1.getObject(CoreConstants.CONFIGURATION_WATCH_LIST);
        assertNotNull("ConfigurationWatchList should be stored in the context", stored);
        assertTrue("Stored object must be a ConfigurationWatchList", stored instanceof ConfigurationWatchList);
        ConfigurationWatchList cwl1 = (ConfigurationWatchList) stored;

        // verify that the main URL was set correctly
        assertEquals("Main URL should be the one supplied to setMainWatchURL", url, cwl1.getMainURL());

        // ------------------------------------------------------------
        // Scenario 2 – the Context already contains a ConfigurationWatchList.
        // The util must clear the existing list and set the new main URL,
        // without creating a new watch list or calling putObject().
        // ------------------------------------------------------------
        Context mockContext = mock(Context.class);
        ConfigurationWatchList mockCWL = mock(ConfigurationWatchList.class);

        // make the context return the existing watch list
        when(mockContext.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(mockCWL);
        // provide a StatusManager to avoid NPEs inside the util
        StatusManager mockStatusManager2 = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager2);

        // invoke the method under test again
        ConfigurationWatchListUtil.setMainWatchURL(mockContext, url);

        // verify that the existing watch list was cleared and the URL set
        verify(mockCWL, times(1)).clear();
        verify(mockCWL, times(1)).setMainURL(url);

        // ensure that the util did NOT try to register a new watch list
        verify(mockContext, never()).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), any());
    }
}
