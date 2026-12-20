package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigurationWatchList_clear_2_STest {

    @Test
    public void testClear() throws Exception {
        // create the watch list instance
        ConfigurationWatchList watchList = new ConfigurationWatchList();

        // create two temporary files
        File tmp1 = File.createTempFile("logback-test-1", ".tmp");
        File tmp2 = File.createTempFile("logback-test-2", ".tmp");
        assertTrue(tmp1.exists());
        assertTrue(tmp2.exists());

        // obtain the internal collections via reflection
        Field watchListField = ConfigurationWatchList.class.getDeclaredField("watchList");
        watchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> internalWatchList = (List<File>) watchListField.get(watchList);

        Field checksumMapField = ConfigurationWatchList.class.getDeclaredField("fileChecksumMap");
        checksumMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<File, Long> internalChecksumMap = (Map<File, Long>) checksumMapField.get(watchList);

        // manually register the temporary files (bypassing the missing addFile API)
        internalWatchList.add(tmp1);
        internalWatchList.add(tmp2);
        internalChecksumMap.put(tmp1, tmp1.lastModified());
        internalChecksumMap.put(tmp2, tmp2.lastModified());

        // verify that the internal structures contain the two files
        assertEquals(2, internalWatchList.size());
        assertEquals(2, internalChecksumMap.size());
        assertTrue(internalWatchList.contains(tmp1));
        assertTrue(internalWatchList.contains(tmp2));
        assertTrue(internalChecksumMap.containsKey(tmp1));
        assertTrue(internalChecksumMap.containsKey(tmp2));

        // now clear the watch list
        watchList.clear();

        // after clear both collections must be empty
        assertTrue(internalWatchList.isEmpty());
        assertTrue(internalChecksumMap.isEmpty());

        // clean up temporary files
        tmp1.delete();
        tmp2.delete();
    }
}
