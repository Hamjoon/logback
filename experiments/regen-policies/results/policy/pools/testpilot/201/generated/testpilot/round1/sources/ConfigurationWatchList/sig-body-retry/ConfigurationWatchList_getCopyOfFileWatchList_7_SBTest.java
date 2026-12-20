package ch.qos.logback.core.joran.spi;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Tests for {@link ConfigurationWatchList#getCopyOfFileWatchList()}.
 * The test verifies that the returned list is a shallow copy of the internal
 * {@code fileWatchList} and that modifications to the returned list do not affect
 * the original list held by {@code ConfigurationWatchList}.
 */
public class ConfigurationWatchList_getCopyOfFileWatchList_7_SBTest {

    @Test
    public void testGetCopyOfFileWatchList() throws Exception {
        // Arrange: create a ConfigurationWatchList and add two temporary files.
        ConfigurationWatchList watchList = new ConfigurationWatchList();
        Path tmp1 = Files.createTempFile("cwl-test-", ".tmp1");
        Path tmp2 = Files.createTempFile("cwl-test-", ".tmp2");
        // Ensure the files are removed after the JVM exits.
        tmp1.toFile().deleteOnExit();
        tmp2.toFile().deleteOnExit();

        File file1 = tmp1.toFile();
        File file2 = tmp2.toFile();

        // The public API to register a file to watch is `add(File)`.
        watchList.add(file1);
        watchList.add(file2);

        // Act: obtain a copy of the internal list.
        List<File> copy = watchList.getCopyOfFileWatchList();

        // Assert: the copy contains exactly the files we added, in any order.
        assertThat("Copy should contain exactly the two added files",
                copy, containsInAnyOrder(file1, file2));

        // Modify the returned list and verify that the internal list is unchanged.
        copy.clear();
        assertThat("Clearing the copy must not affect the original list size",
                watchList.getCopyOfFileWatchList(), hasSize(2));

        // Add a new file to the original watch list and ensure a fresh copy reflects it.
        Path tmp3 = Files.createTempFile("cwl-test-", ".tmp3");
        tmp3.toFile().deleteOnExit();
        File file3 = tmp3.toFile();
        watchList.add(file3);

        List<File> newCopy = watchList.getCopyOfFileWatchList();
        assertThat("New copy should now contain three files",
                newCopy, containsInAnyOrder(file1, file2, file3));
    }
}
