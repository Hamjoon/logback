package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.io.File;
import java.net.URL;

import static org.junit.Assert.*;

public class ConfigurationWatchList_watchPredicateFulfilled_4_SBTest {

    @Test
    public void testWatchPredicateFulfilled() throws Exception {
        // -----------------------------------------------------------------
        // 1. No conditions satisfied → should return false
        // -----------------------------------------------------------------
        ConfigurationWatchList cwlNone = new ConfigurationWatchList();
        assertFalse("When no URLs, files or main URL are set the predicate must be false",
                cwlNone.watchPredicateFulfilled());

        // -----------------------------------------------------------------
        // 2. Main URL set AND non‑empty file list → should return true
        // -----------------------------------------------------------------
        ConfigurationWatchList cwlMainAndFile = new ConfigurationWatchList();
        // set a dummy main URL (any URL works)
        URL mainUrl = new URL("file:/tmp/main.xml");
        // the method setMainURL is package‑private in Logback, so we use reflection
        java.lang.reflect.Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(cwlMainAndFile, mainUrl);
        // add a file to the watch list
        File dummyFile = File.createTempFile("dummy", ".xml");
        dummyFile.deleteOnExit();
        cwlMainAndFile.addToFileWatchList(dummyFile);
        assertTrue("When main URL is set and file list is non‑empty the predicate must be true",
                cwlMainAndFile.watchPredicateFulfilled());

        // -----------------------------------------------------------------
        // 3. URL list contains a .properties URL → should return true
        // -----------------------------------------------------------------
        ConfigurationWatchList cwlUrlProps = new ConfigurationWatchList();
        URL propsUrl = new URL("file:/tmp/config.properties");
        cwlUrlProps.addToWatchList(propsUrl);
        assertTrue("When URL list contains a .properties URL the predicate must be true",
                cwlUrlProps.watchPredicateFulfilled());

        // -----------------------------------------------------------------
        // 4. File watch list contains a .properties file → should return true
        // -----------------------------------------------------------------
        ConfigurationWatchList cwlFileProps = new ConfigurationWatchList();
        File propsFile = File.createTempFile("config", ".properties");
        propsFile.deleteOnExit();
        cwlFileProps.addToFileWatchList(propsFile);
        assertTrue("When file watch list contains a .properties file the predicate must be true",
                cwlFileProps.watchPredicateFulfilled());

        // -----------------------------------------------------------------
        // 5. Non‑properties URL and file, no main URL → should return false
        // -----------------------------------------------------------------
        ConfigurationWatchList cwlNegative = new ConfigurationWatchList();
        URL nonPropsUrl = new URL("file:/tmp/other.xml");
        cwlNegative.addToWatchList(nonPropsUrl);
        File nonPropsFile = File.createTempFile("other", ".xml");
        nonPropsFile.deleteOnExit();
        cwlNegative.addToFileWatchList(nonPropsFile);
        assertFalse("When none of the conditions are met the predicate must be false",
                cwlNegative.watchPredicateFulfilled());
    }
}
