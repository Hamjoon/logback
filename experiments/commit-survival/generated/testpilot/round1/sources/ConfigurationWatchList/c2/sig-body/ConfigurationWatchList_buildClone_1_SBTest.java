package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ConfigurationWatchList_buildClone_1_SBTest {

    @Test
    public void testBuildClone() throws Exception {
        // ----- arrange -------------------------------------------------------
        ConfigurationWatchList original = new ConfigurationWatchList();

        // set mainURL via reflection (no public setter)
        URL mainUrl = new URL("file:/tmp/main.xml");
        java.lang.reflect.Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(original, mainUrl);

        // prepare file watch list
        List<File> files = new ArrayList<>();
        files.add(new File("src/test/resources/file1.xml"));
        files.add(new File("src/test/resources/file2.xml"));
        java.lang.reflect.Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        fileWatchListField.set(original, new ArrayList<>(files));

        // prepare last‑modified list
        List<Long> lastModified = new ArrayList<>();
        lastModified.add(123L);
        lastModified.add(456L);
        java.lang.reflect.Field lastModifiedField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lastModifiedField.setAccessible(true);
        lastModifiedField.set(original, new ArrayList<>(lastModified));

        // ----- act -----------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // ----- assert --------------------------------------------------------
        // main URL must be equal
        assertEquals(mainUrl, clone.getMainURL());

        // file watch list must be equal but not the same instance
        assertEquals(files, clone.getFileWatchList());
        assertNotSame(original.getFileWatchList(), clone.getFileWatchList());

        // last‑modified list must be equal but not the same instance
        assertEquals(lastModified, clone.getLastModifiedList());
        assertNotSame(original.getLastModifiedList(), clone.getLastModifiedList());

        // modifications to the original after cloning must not affect the clone
        original.getFileWatchList().add(new File("src/test/resources/file3.xml"));
        original.getLastModifiedList().add(789L);
        assertEquals(2, clone.getFileWatchList().size());
        assertEquals(2, clone.getLastModifiedList().size());
    }
}
