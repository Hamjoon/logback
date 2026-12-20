package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.io.File;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurationWatchList_getCopyOfFileWatchList_6_STest {

    @Test
    public void testGetCopyOfFileWatchList() {
        // Arrange: create a watch list and add two files
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        File file1 = new File("test1.xml");
        File file2 = new File("test2.xml");
        watchList.addFile(file1);
        watchList.addFile(file2);

        // Act: obtain a copy of the internal list
        List<File> copy1 = watchList.getCopyOfFileWatchList();

        // Assert: the copy contains exactly the files we added (order not important)
        assertThat(copy1, containsInAnyOrder(file1, file2));
        assertEquals(2, copy1.size());

        // Assert: each call returns a new list instance (not the same reference)
        List<File> copy2 = watchList.getCopyOfFileWatchList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Act: modify the first copy (clear it)
        copy1.clear();

        // Assert: the internal list inside ConfigurationWatchList is unchanged
        List<File> copyAfterModification = watchList.getCopyOfFileWatchList();
        assertThat(copyAfterModification, containsInAnyOrder(file1, file2));
        assertEquals("Internal list should remain unchanged after external modification",
                     2, copyAfterModification.size());
    }
}
