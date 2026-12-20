package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class ConfigurationWatchList_buildClone_1_SBTest {

    @Test
    public void testBuildClone() throws Exception {
        // Prepare original ConfigurationWatchList
        ConfigurationWatchList original = new ConfigurationWatchList();

        URL mainUrl = new URL("file:/tmp/main.xml");
        original.mainURL = mainUrl;

        List<File> fileList = new ArrayList<>();
        fileList.add(new File("test1.xml"));
        fileList.add(new File("test2.xml"));
        original.fileWatchList = fileList;

        List<Long> lmList = new ArrayList<>();
        lmList.add(123L);
        lmList.add(456L);
        original.lastModifiedList = lmList;

        // Invoke the method under test
        ConfigurationWatchList clone = original.buildClone();

        // Verify that a new instance is returned
        assertNotSame("Clone should be a different instance", original, clone);

        // Verify that the mainURL reference is copied (shallow copy)
        assertSame("mainURL should be the same reference", original.mainURL, clone.mainURL);

        // Verify that fileWatchList is a deep copy (different list instance but equal content)
        assertNotSame("fileWatchList should be a different list instance", original.fileWatchList, clone.fileWatchList);
        assertThat("fileWatchList contents should be equal", clone.fileWatchList, Matchers.containsInAnyOrder(
                original.fileWatchList.get(0), original.fileWatchList.get(1)));

        // Verify that lastModifiedList is a deep copy (different list instance but equal content)
        assertNotSame("lastModifiedList should be a different list instance", original.lastModifiedList, clone.lastModifiedList);
        assertThat("lastModifiedList contents should be equal", clone.lastModifiedList, Matchers.containsInAnyOrder(
                original.lastModifiedList.get(0), original.lastModifiedList.get(1)));

        // Mutate original lists and ensure clone is unaffected
        original.fileWatchList.add(new File("test3.xml"));
        original.lastModifiedList.add(789L);

        assertEquals("Clone fileWatchList size should remain unchanged", 2, clone.fileWatchList.size());
        assertEquals("Clone lastModifiedList size should remain unchanged", 2, clone.lastModifiedList.size());
    }
}
