package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.net.URL;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_SBTest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // -------------------------------------------------
        // Scenario 1 – no ConfigurationWatchList present in the Context
        // -------------------------------------------------
        Context ctx1 = mock(Context.class);
        // getObject returns null → a new CWL must be created and stored
        when(ctx1.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        URL url1 = new URL("file:/tmp/config1.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx1, url1);

        // Capture the object that was put into the context
        ArgumentCaptor<ConfigurationWatchList> captor1 = ArgumentCaptor.forClass(ConfigurationWatchList.class);
        verify(ctx1).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), captor1.capture());

        ConfigurationWatchList createdCwl = captor1.getValue();
        assertNotNull("A ConfigurationWatchList should have been created", createdCwl);
        // The newly created Cwl should have its main URL set to the supplied URL
        assertEquals("The main URL of the created ConfigurationWatchList is incorrect", url1, createdCwl.getMainURL());

        // -------------------------------------------------
        // Scenario 2 – a ConfigurationWatchList already exists in the Context
        // -------------------------------------------------
        Context ctx2 = mock(Context.class);
        ConfigurationWatchList existingCwl = mock(ConfigurationWatchList.class);
        when(ctx2.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(existingCwl);

        URL url2 = new URL("file:/tmp/config2.xml");
        ConfigurationWatchListUtil.setMainWatchURL(ctx2, url2);

        // The existing Cwl must be cleared before the new URL is set
        verify(existingCwl).clear();
        // The new main URL must be set on the existing Cwl
        verify(existingCwl).setMainURL(eq(url2));
        // No new object should be put into the context because one already exists
        verify(ctx2, never()).putObject(eq(CoreConstants.CONFIGURATION_WATCH_LIST), any());
    }
}
