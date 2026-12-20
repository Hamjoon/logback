package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ConfigurationWatchList_getCopyOfFileWatchList_6_SBTest {

    @Test
    public void testGetCopyOfFileWatchList() {
        // Arrange – create a watch list with a mocked ContextAwareBase
        ContextAwareBase mockContext = Mockito.mock(ContextAwareBase.class);
        ConfigurationWatchList watchList = new ConfigurationWatchList(mockContext);

        // Add a couple of files to the watch list using the public API
        File file1 = new File("test1.xml");
        File file2 = new File("test2.xml");
        watchList.addFile(file1);
        watchList.addFile(file2);

        // Act – obtain a copy of the internal file‑watch list
        List<File> copy1 = watchList.getCopyOfFileWatchList();

        // Assert – the copy contains exactly the files we added, in any order
        assertThat(copy1, hasSize(2));
        assertThat(copy1, containsInAnyOrder(file1, file2));

        // Modify the returned copy and verify that the internal list is unaffected
        copy1.remove(file1);
        assertThat(copy1, hasSize(1)); // the copy itself changed

        // Retrieve a fresh copy from the watch list and verify it still contains both files
        List<File> copy2 = watchList.getCopyOfFileWatchList();
        assertThat(copy2, hasSize(2));
        assertThat(copy2, containsInAnyOrder(file1, file2));

        // Ensure the two copies are distinct objects (i.e., a true copy, not a reference)
        assertNotSame(copy1, copy2);
    }
}
