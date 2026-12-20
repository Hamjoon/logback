package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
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

        // create two temporary files and add them to the watch list
        File tmp1 = File.createTempFile("logback-test-1", ".tmp");
        File tmp2 = File.createTempFile("logback-test-2", ".tmp");
        // make sure the files exist (they do, but be explicit)
        assertTrue(tmp1.exists());
        assertTrue(tmp2.exists());

        // use the public API to register the files
        watchList.addFile(tmp1);
        watchList.addFile(tmp2);

        // obtain the internal collections via reflection
        Field watchListField = ConfigurationWatchList.class.getDeclaredField("watchList");
        watchListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<File> internalWatchList = (List<File>) watchListField.get(watchList);

        Field checksumMapField = ConfigurationWatchList.class.getDeclaredField("fileChecksumMap");
        checksumMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<File, Long> internalChecksumMap = (Map<File, Long>) checksumMapField.get(watchList);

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
