package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileStoreUtilTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /**
     * Verify that two existing files located on the same file system are reported
     * as being on the same {@link java.nio.file.FileStore}.
     */
    @Test
    public void testAreOnSameFileStore_returnsTrueForSameStore() throws Exception {
        // arrange – create two temporary files in the same temporary directory
        File fileA = tempFolder.newFile("a.log");
        File fileB = tempFolder.newFile("b.log");

        // act
        boolean result = FileStoreUtil.areOnSameFileStore(fileA, fileB);

        // assert
        assertTrue("Files on the same temporary directory should be on the same FileStore", result);
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the first
     * argument does not exist.
     */
    @Test
    public void testAreOnSameFileStore_firstFileMissing_throwsIllegalArgumentException() throws Exception {
        // arrange
        File missing = new File(tempFolder.getRoot(), "does-not-exist.log");
        File existent = tempFolder.newFile("present.log");

        // act & assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> FileStoreUtil.areOnSameFileStore(missing, existent)
        );

        assertThat(thrown.getMessage(), containsString("does not exist"));
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the second
     * argument does not exist.
     */
    @Test
    public void testAreOnSameFileStore_secondFileMissing_throwsIllegalArgumentException() throws Exception {
        // arrange
        File existent = tempFolder.newFile("present.log");
        File missing = new File(tempFolder.getRoot(), "does-not-exist.log");

        // act & assert
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> FileStoreUtil.areOnSameFileStore(existent, missing)
        );

        assertThat(thrown.getMessage(), containsString("does not exist"));
    }

    /**
     * Simulate a failure inside {@link Files#getFileStore(Path)} and verify that
     * {@link FileStoreUtil#areOnSameFileStore(File, File)} wraps the original
     * exception into a {@link RolloverFailure}.
     *
     * This test uses Mockito's ability to mock static methods (requires mockito‑inline
     * on the classpath). No production code is mocked – only the JDK static method,
     * which is permissible for unit‑testing internal failure handling.
     */
    @Test
    public void testAreOnSameFileStore_filesGetFileStoreThrowsException_wrapsInRolloverFailure() throws Exception {
        // arrange – two regular temporary files (existence check will pass)
        File fileA = tempFolder.newFile("a.log");
        File fileB = tempFolder.newFile("b.log");

        // mock static Files#getFileStore to throw an IOException for any Path
        try (MockedStatic<Files> mockedFiles = Mockito.mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.getFileStore(Mockito.any(Path.class)))
                    .thenThrow(new IOException("simulated I/O failure"));

            // act & assert
            RolloverFailure failure = assertThrows(
                    RolloverFailure.class,
                    () -> FileStoreUtil.areOnSameFileStore(fileA, fileB)
            );

            assertThat(failure.getMessage(),
                    containsString("Failed to check file store equality"));
            assertThat(failure.getCause(), instanceOf(IOException.class));
            assertThat(failure.getCause().getMessage(), is("simulated I/O failure"));
        }
    }

    /**
     * Helper for JUnit‑4.13+ that mimics {@code Assert.assertThrows} from JUnit‑5.
     */
    private static <T extends Throwable> T assertThrows(Class<T> expectedType, Runnable executable) {
        try {
            executable.run();
        } catch (Throwable actualThrown) {
            if (expectedType.isInstance(actualThrown)) {
                @SuppressWarnings("unchecked")
                T casted = (T) actualThrown;
                return casted;
            } else {
                String mismatchMessage = String.format(
                        "Expected exception of type %s but got %s",
                        expectedType.getName(),
                        actualThrown.getClass().getName()
                );
                AssertionError error = new AssertionError(mismatchMessage, actualThrown);
                throw error;
            }
        }
        String message = String.format("Expected exception of type %s but no exception was thrown", expectedType.getName());
        throw new AssertionError(message);
    }
}
