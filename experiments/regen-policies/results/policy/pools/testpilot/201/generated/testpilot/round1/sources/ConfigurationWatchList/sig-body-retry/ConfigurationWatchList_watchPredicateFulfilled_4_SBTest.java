package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_watchPredicateFulfilled_4_SBTest {

    @SuppressWarnings("unchecked")
    private static void addFileViaReflection(ConfigurationWatchList cwl, File file) throws Exception {
        // The real ConfigurationWatchList may not expose a public addToFileWatchList method.
        // We therefore manipulate the internal fileWatchList directly.
        Field fileListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileListField.setAccessible(true);
        List<File> fileList = (List<File>) fileListField.get(cwl);
        fileList.add(file);
    }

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
        // the field mainURL is package‑private, so we use reflection
        Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(cwlMainAndFile, mainUrl);
        // add a file to the watch list via reflection
        File dummyFile = File.createTempFile("dummy", ".xml");
        dummyFile.deleteOnExit();
        addFileViaReflection(cwlMainAndFile, dummyFile);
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
        addFileViaReflection(cwlFileProps, propsFile);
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
        addFileViaReflection(cwlNegative, nonPropsFile);
        assertFalse("When none of the conditions are met the predicate must be false",
                cwlNegative.watchPredicateFulfilled());
    }
}
