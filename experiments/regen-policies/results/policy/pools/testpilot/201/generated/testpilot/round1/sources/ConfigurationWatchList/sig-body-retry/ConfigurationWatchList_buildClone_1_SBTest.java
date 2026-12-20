package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.MD5Util;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigurationWatchList_buildClone_1_SBTest {

    @Test
    public void testBuildClone() throws Exception {
        // ----- arrange original ConfigurationWatchList -----
        ConfigurationWatchList original = new ConfigurationWatchList();

        // set mainURL via reflection (the setter is package‑private)
        URL mainUrl = new URL("file:/tmp/main.xml");
        Field mainUrlField = ConfigurationWatchList.class.getDeclaredField("mainURL");
        mainUrlField.setAccessible(true);
        mainUrlField.set(original, mainUrl);

        // populate the fileWatchList directly via reflection (addFile(URL) is not public in this version)
        List<File> fileWatchList = new ArrayList<>();
        fileWatchList.add(new File("/tmp/config1.xml"));
        Field fileWatchListField = ConfigurationWatchList.class.getDeclaredField("fileWatchList");
        fileWatchListField.setAccessible(true);
        fileWatchListField.set(original, fileWatchList);

        // populate the internal lists (lastModifiedList & lastHashList) via reflection
        List<Long> lastModified = new ArrayList<>();
        lastModified.add(123456L);
        Field lmField = ConfigurationWatchList.class.getDeclaredField("lastModifiedList");
        lmField.setAccessible(true);
        lmField.set(original, lastModified);

        List<Long> lastHash = new ArrayList<>();
        // use a deterministic dummy hash value – the real MD5Util method is not available in this version
        long dummyHash = 0xDEADBEEFL;
        lastHash.add(dummyHash);
        Field lhField = ConfigurationWatchList.class.getDeclaredField("lastHashList");
        lhField.setAccessible(true);
        lhField.set(original, lastHash);

        // ----- act: build the clone -----
        ConfigurationWatchList clone = original.buildClone();

        // ----- assert: mainURL is copied (same reference is acceptable) -----
        assertEquals("mainURL should be equal", mainUrl, clone.getMainURL());

        // ----- assert: fileWatchList is a deep copy (different object, same content) -----
        @SuppressWarnings("unchecked")
        List<File> originalFileList = (List<File>) fileWatchListField.get(original);
        @SuppressWarnings("unchecked")
        List<File> cloneFileList = (List<File>) fileWatchListField.get(clone);
        assertNotSame("fileWatchList should be a new list instance", originalFileList, cloneFileList);
        assertEquals("fileWatchList should contain the same elements", originalFileList, cloneFileList);

        // ----- assert: lastModifiedList is a deep copy -----
        @SuppressWarnings("unchecked")
        List<Long> originalLm = (List<Long>) lmField.get(original);
        @SuppressWarnings("unchecked")
        List<Long> cloneLm = (List<Long>) lmField.get(clone);
        assertNotSame("lastModifiedList should be a new list instance", originalLm, cloneLm);
        assertEquals("lastModifiedList should contain the same elements", originalLm, cloneLm);

        // ----- assert: lastHashList is a deep copy -----
        @SuppressWarnings("unchecked")
        List<Long> originalLh = (List<Long>) lhField.get(original);
        @SuppressWarnings("unchecked")
        List<Long> cloneLh = (List<Long>) lhField.get(clone);
        assertNotSame("lastHashList should be a new list instance", originalLh, cloneLh);
        assertEquals("lastHashList should contain the same elements", originalLh, cloneLh);

        // ----- mutate original and ensure clone is unaffected -----
        originalFileList.add(new File("/tmp/extra.xml"));
        originalLm.add(999L);
        originalLh.add(888L);

        assertEquals("clone fileWatchList size should stay unchanged", 1, cloneFileList.size());
        assertEquals("clone lastModifiedList size should stay unchanged", 1, cloneLm.size());
        assertEquals("clone lastHashList size should stay unchanged", 1, cloneLh.size());
    }
}
