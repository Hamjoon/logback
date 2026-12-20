package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileFilterUtil_findHighestCounter_Test {

    /**
     * Temporary directory provided by JUnit – used only to create dummy {@link File} objects.
     */
    @TempDir
    Path temporaryFolder;

    /**
     * Helper that creates a {@link File} instance inside the temporary folder.
     */
    private File file(String name) {
        return temporaryFolder.resolve(name).toFile();
    }

    @Test
    void findHighestCounter_returnsMaximumCounter() {
        // Arrange – create an array of dummy files.
        File[] matchingFiles = new File[] { file("log-2023-01-01-001.txt"), file("log-2023-01-01-010.txt"), file("log-2023-01-01-005.txt") };
        String stemRegex = "log-\\d{4}-\\d{2}-\\d{2}-(\\d{3})\\.txt";
        // Mock the static method extractCounter to return the counters we expect.
        try (MockedStatic<FileFilterUtil> mockedStatic = mockStatic(FileFilterUtil.class)) {
            // Delegate to the real method for any calls we are not explicitly stubbing.
            mockedStatic.when(() -> FileFilterUtil.extractCounter(any(File.class), anyString())).thenAnswer(invocation -> {
                File f = invocation.getArgument(0);
                // Simple extraction based on the file name pattern used above.
                // This mimics the real implementation without relying on it.
                String name = f.getName();
                // Extract the three‑digit number before the extension.
                return Integer.parseInt(name.substring(name.lastIndexOf('-') + 1, name.lastIndexOf('.')));
            });
            // Act
            int highest = FileFilterUtil.findHighestCounter(matchingFiles, stemRegex);
            // Assert – the highest counter among 1, 10 and 5 is 10.
            assertEquals(10, highest, "findHighestCounter should return the maximum counter value");
        }
    }

    @Test
    void findHighestCounter_withEmptyArray_returnsMinValue() {
        // Arrange
        File[] emptyArray = new File[0];
        String stemRegex = "any-regex";
        // No need to mock extractCounter because the loop body will never be executed.
        // Act
        int result = FileFilterUtil.findHighestCounter(emptyArray, stemRegex);
        // Assert – per the implementation the method returns Integer.MIN_VALUE for an empty array.
        assertEquals(Integer.MIN_VALUE, result, "When the input array is empty the method should return Integer.MIN_VALUE");
    }

    /**
     * The method does not guard against a {@code null} array; it iterates over it,
     * which leads to a {@link NullPointerException}. This test confirms that behaviour.
     */
    @Test
    void testFindHighestCounter_NullArray_throwsNullPointerException() {
        // Arrange
        File[] nullArray = null;
        String stemRegex = ".*";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> FileFilterUtil.findHighestCounter(nullArray, stemRegex), "Calling findHighestCounter with a null File[] should throw NullPointerException");
    }
}
