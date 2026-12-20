package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SBTest {

    @Test
    public void testSetMainURL() throws Exception {
        // ---------- non‑null URL ----------
        ConfigurationWatchList cwl = Mockito.spy(new ConfigurationWatchList());

        // create a temporary file and obtain its URL
        File tempFile = File.createTempFile("cwlTest", ".tmp");
        tempFile.deleteOnExit();
        URL url = tempFile.toURI().toURL();

        // invoke the method under test
        cwl.setMainURL(url);

        // verify that addAsFileToWatch(URL) was called exactly once with the same URL
        Mockito.verify(cwl, Mockito.times(1)).addAsFileToWatch(url);

        // reflectively check that the private field 'mainURL' was set correctly
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertEquals("mainURL should be set to the supplied URL", url, mainURLField.get(cwl));

        // ---------- null URL ----------
        ConfigurationWatchList cwlNull = Mockito.spy(new ConfigurationWatchList());

        // invoke with null
        cwlNull.setMainURL(null);

        // addAsFileToWatch must not be called for a null argument
        Mockito.verify(cwlNull, Mockito.never()).addAsFileToWatch(Mockito.any(URL.class));

        // mainURL field must be null
        Field mainURLFieldNull = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLFieldNull.setAccessible(true);
        assertNull("mainURL should be null when setMainURL(null) is called", mainURLFieldNull.get(cwlNull));
    }
}
