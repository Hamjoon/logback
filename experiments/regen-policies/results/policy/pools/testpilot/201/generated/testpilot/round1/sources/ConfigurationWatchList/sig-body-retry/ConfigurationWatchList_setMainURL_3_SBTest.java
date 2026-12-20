package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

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

        // ---- verify that the private field 'mainURL' was set correctly ----
        Field mainURLField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLField.setAccessible(true);
        assertEquals("mainURL should be set to the supplied URL", url, mainURLField.get(cwl));

        // ---- verify that the file derived from the URL was added to the watch list ----
        // the watch list is stored in a private field named 'filesToWatch' (as in Logback's source)
        Field watchListField = ConfigurationWatchList.class.getDeclaredField("filesToWatch");
        watchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> watchList = (List<File>) watchListField.get(cwl);
        assertNotNull("filesToWatch list should have been initialised", watchList);
        assertTrue("The temporary file should have been added to the watch list",
                watchList.contains(tempFile));

        // ---------- null URL ----------
        ConfigurationWatchList cwlNull = Mockito.spy(new ConfigurationWatchList());

        // invoke with null
        cwlNull.setMainURL(null);

        // ---- mainURL field must be null ----
        Field mainURLFieldNull = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainURLFieldNull.setAccessible(true);
        assertNull("mainURL should be null when setMainURL(null) is called", mainURLFieldNull.get(cwlNull));

        // ---- watch list must remain empty (no file added) ----
        Field watchListFieldNull = ConfigurationWatchList.class.getDeclaredField("filesToWatch");
        watchListFieldNull.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> watchListNull = (List<File>) watchListFieldNull.get(cwlNull);
        assertNotNull("filesToWatch list should have been initialised even for null URL", watchListNull);
        assertTrue("Watch list must be empty when setMainURL(null) is called", watchListNull.isEmpty());
    }
}
