package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#buildClone()}.
 */
public class ConfigurationWatchList_buildClone_1_SBTest {

    @Test
    public void testBuildClone() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a dummy URL (the actual value is irrelevant for the clone logic)
        URL mainUrl = new URL("file:/dummy/main.xml");

        // create two temporary files to populate the watch list
        File file1 = File.createTempFile("watchlist-test-1", ".tmp");
        File file2 = File.createTempFile("watchlist-test-2", ".tmp");
        file1.deleteOnExit();
        file2.deleteOnExit();

        List<File> fileWatchList = new ArrayList<>(Arrays.asList(file1, file2));
        List<Long> lastModifiedList = new ArrayList<>(Arrays.asList(file1.lastModified(), file2.lastModified()));

        ConfigurationWatchList original = new ConfigurationWatchList();
        // fields are package‑private, we are in the same package so we can set them directly
        original.mainURL = mainUrl;
        original.fileWatchList = fileWatchList;
        original.lastModifiedList = lastModifiedList;

        // ----- act -----------------------------------------------------------
        ConfigurationWatchList clone = original.buildClone();

        // ----- assert --------------------------------------------------------
        // mainURL should be the same reference (shallow copy)
        assertSame("mainURL reference should be identical", original.mainURL, clone.mainURL);

        // fileWatchList and lastModifiedList should be deep‑copied (new list objects)
        assertNotSame("fileWatchList should be a different list instance", original.fileWatchList, clone.fileWatchList);
        assertNotSame("lastModifiedList should be a different list instance", original.lastModifiedList, clone.lastModifiedList);

        // but their contents must be equal
        assertThat(clone.fileWatchList, containsInAnyOrder(file1, file2));
        assertThat(clone.lastModifiedList, containsInAnyOrder(file1.lastModified(), file2.lastModified()));

        // mutating the original lists must not affect the clone
        File extraFile = File.createTempFile("watchlist-test-extra", ".tmp");
        extraFile.deleteOnExit();
        original.fileWatchList.add(extraFile);
        original.lastModifiedList.add(0L);

        // clone should still contain only the original two elements
        assertThat("clone's fileWatchList size should remain unchanged",
                clone.fileWatchList, hasSize(2));
        assertThat("clone's lastModifiedList size should remain unchanged",
                clone.lastModifiedList, hasSize(2));
        assertThat(clone.fileWatchList, not(hasItem(extraFile)));
        assertThat(clone.lastModifiedList, not(hasItem(0L)));
    }
}
