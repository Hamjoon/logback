package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_setMainURL_3_SBDTest {

    @Test
    public void testSetMainURL() throws Exception {
        // Create a spy so we can verify internal calls while still executing real logic
        ConfigurationWatchList watchList = Mockito.spy(new ConfigurationWatchList());

        // --------------------------------------------------------------------
        // 1) Passing a null URL – mainURL should become null and no watch should be added
        // --------------------------------------------------------------------
        watchList.setMainURL(null);

        // Verify the internal field 'mainURL' is null
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertNull("mainURL must be null after setting null", mainURLField.get(watchList));

        // Verify that the protected method addAsFileToWatch was NOT invoked
        Mockito.verify(watchList, Mockito.never())
                .addAsFileToWatch(Mockito.any(URL.class));

        // --------------------------------------------------------------------
        // 2) Passing a non‑null URL – mainURL should be stored and the file should be watched
        // --------------------------------------------------------------------
        // Create a temporary file to obtain a valid URL
        File tempFile = File.createTempFile("logback-test", ".xml");
        tempFile.deleteOnExit();
        URL testURL = tempFile.toURI().toURL();

        // Reset interactions on the spy before the next call
        Mockito.reset(watchList);

        // Invoke the method under test with a real URL
        watchList.setMainURL(testURL);

        // Verify the internal field now holds the supplied URL
        assertEquals("mainURL must be set to the supplied URL", testURL, mainURLField.get(watchList));

        // Verify that addAsFileToWatch was called exactly once with the same URL
        Mockito.verify(watchList, Mockito.times(1)).addAsFileToWatch(testURL);
    }
}
