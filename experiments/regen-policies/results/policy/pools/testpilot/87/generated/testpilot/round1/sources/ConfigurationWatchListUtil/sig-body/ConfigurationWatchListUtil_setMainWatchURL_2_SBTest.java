package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchListUtil_setMainWatchURL_2_SBTest {

    @Test
    public void testSetMainWatchURL() throws Exception {
        // -------------------------------------------------
        // Scenario 1: no ConfigurationWatchList present in the Context
        // -------------------------------------------------
        Context context1 = Mockito.mock(Context.class);
        // Simulate missing watch list
        Mockito.when(context1.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(null);

        URL url1 = new URL("file:/tmp/config1.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context1, url1);

        // Capture the object that was put into the context
        ArgumentCaptor<Object> putCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context1).putObject(Mockito.eq(CoreConstants.CONFIGURATION_WATCH_LIST), putCaptor.capture());

        Object captured = putCaptor.getValue();
        assertTrue("The object stored in the context must be a ConfigurationWatchList", captured instanceof ConfigurationWatchList);
        ConfigurationWatchList cwl1 = (ConfigurationWatchList) captured;

        // Verify that the newly created watch list is correctly initialised
        assertEquals("The watch list must retain the supplied context", context1, cwl1.getContext());
        assertEquals("The main URL must be set to the supplied URL", url1, cwl1.getMainURL());

        // -------------------------------------------------
        // Scenario 2: an existing ConfigurationWatchList is already present
        // -------------------------------------------------
        Context context2 = Mockito.mock(Context.class);
        ConfigurationWatchList existingCWL = Mockito.mock(ConfigurationWatchList.class);
        // Simulate existing watch list
        Mockito.when(context2.getObject(CoreConstants.CONFIGURATION_WATCH_LIST)).thenReturn(existingCWL);

        URL url2 = new URL("file:/tmp/config2.xml");
        ConfigurationWatchListUtil.setMainWatchURL(context2, url2);

        // The existing watch list should be cleared and the new URL set
        Mockito.verify(existingCWL).clear();
        Mockito.verify(existingCWL).setMainURL(url2);
        // No new object should be put into the context
        Mockito.verify(context2, Mockito.never()).putObject(Mockito.anyString(), Mockito.any());
    }
}
