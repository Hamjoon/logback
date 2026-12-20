package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are actually needed, but kept to match the template
@ExtendWith(MockitoExtension.class)
class ConfigurationWatchList_getCopyOfFileWatchList_Test {

    private ConfigurationWatchList watchList;

    @BeforeEach
    void setupBeforeEach() {
        watchList = new ConfigurationWatchList();
    }

    @Test
    void getCopyOfFileWatchList_ReturnsEmptyList_WhenNoFilesAdded() {
        // Given: a freshly created ConfigurationWatchList (no files added)
        // When
        List<File> copy = watchList.getCopyOfFileWatchList();
        // Then
        assertNotNull(copy, "The returned list should never be null");
        assertTrue(copy.isEmpty(), "The returned list should be empty when no files have been added");
    }

    @Test
    void getCopyOfFileWatchList_ReturnsCopyWithSameElements_InInsertionOrder() throws MalformedURLException {
        // Given: three files added via the public addToWatchList(URL) method
        File file1 = new File("src/test/resources/file1.xml");
        File file2 = new File("src/test/resources/file2.xml");
        File file3 = new File("src/test/resources/file3.xml");
        watchList.addToWatchList(file1.toURI().toURL());
        watchList.addToWatchList(file2.toURI().toURL());
        watchList.addToWatchList(file3.toURI().toURL());
        // When
        List<File> copy = watchList.getCopyOfFileWatchList();
        // Then
        assertEquals(3, copy.size(), "Copy should contain three elements");
        assertEquals(file1.getName(), copy.get(0).getName(), "First element should match the first file added");
        assertEquals(file2.getName(), copy.get(1).getName(), "Second element should match the second file added");
        assertEquals(file3.getName(), copy.get(2).getName(), "Third element should match the third file added");
        // Ensure it is a true copy (modifying the copy does not affect the internal list)
        copy.add(new File("src/test/resources/extra.xml"));
        List<File> secondCall = watchList.getCopyOfFileWatchList();
        assertEquals(3, secondCall.size(), "Modifying the returned list must not change the internal watch list");
    }

    @Test
    void getCopyOfFileWatchList_ReturnsNewInstanceEachCall() throws MalformedURLException {
        // Given: a single file added
        File file = new File("src/test/resources/single.xml");
        watchList.addToWatchList(file.toURI().toURL());
        // When
        List<File> firstCopy = watchList.getCopyOfFileWatchList();
        List<File> secondCopy = watchList.getCopyOfFileWatchList();
        // Then
        assertNotSame(firstCopy, secondCopy, "Each invocation should return a new List instance");
        assertEquals(firstCopy, secondCopy, "Both copies should contain the same elements");
    }
}
