package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import java.io.File;
import java.io.IOException;
import java.io.FileNotFoundException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ResilientFileOutputStream_getDescription_Test {

    private ResilientFileOutputStream resilientFileOutputStream;

    private File tempFile;

    @BeforeEach
    void setupBeforeEach() throws FileNotFoundException {
        // Create a temporary file that will be used by the ResilientFileOutputStream.
        tempFile = new File(System.getProperty("java.io.tmpdir"), "ResilientFileOutputStreamTest_" + System.nanoTime() + ".log");
        // Ensure the file exists so that FileOutputStream can open it.
        try {
            if (!tempFile.createNewFile()) {
                throw new IOException("Unable to create temporary file for test.");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // Instantiate the class under test.
        // append = false, bufferSize = 1024 (arbitrary non‑zero value)
        resilientFileOutputStream = new ResilientFileOutputStream(tempFile, false, 1024);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the stream if it implements Closeable.
        try {
            if (resilientFileOutputStream != null) {
                resilientFileOutputStream.close();
            }
        } catch (Exception ignored) {
            // Ignored – we are cleaning up anyway.
        }
        // Delete the temporary file.
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }

    /**
     * Supplies test arguments for {@link #getDescription_withNonNullAbsoluteFile(String, String)}.
     *
     * @return a stream of arguments: (filePath, expectedDescription)
     */
    private static Stream<Arguments> provideFilePaths() {
        return Stream.of(Arguments.of("/var/log/app.log", "file [/var/log/app.log]"));
    }

    @Test
    void getDescription_returnsFilePath() {
        // when
        String description = resilientFileOutputStream.getDescription();
        // then
        assertEquals("file [" + tempFile + "]", description);
    }

    /**
     * Parameterized test that verifies {@code getDescription()} returns the expected
     * string when the internal {@code file} field is set to a non‑null absolute path.
     *
     * <p>The internal field is private, therefore reflection is used to inject the
     * desired {@link File} instance without needing the file to actually exist on
     * the filesystem.</p>
     *
     * @param filePath the absolute path to inject into the stream
     * @param expected the exact string that {@code getDescription()} should return
     */
    @ParameterizedTest(name = "[{index}] filePath=''{0}'' → expected=''{1}''")
    @MethodSource("provideFilePaths")
    void getDescription_withNonNullAbsoluteFile(String filePath, String expected) throws Exception {
        // Create an instance with a dummy file – the actual value will be overwritten.
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(new File("dummy"), false, 1024);
        // Use reflection to set the private 'file' field to the desired absolute path.
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(rfos, new File(filePath));
        // when
        String description = rfos.getDescription();
        // then
        assertEquals(expected, description);
        // Cleanup the instance.
        rfos.close();
    }
}