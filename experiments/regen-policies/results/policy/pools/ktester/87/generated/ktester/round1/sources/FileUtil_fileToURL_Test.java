package ch.qos.logback.core.util;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class FileUtil_fileToURL_Test {

    /**
     * List of temporary files that must be deleted after each test.
     */
    private final List<File> cleanupList = new ArrayList<>();

    /**
     * Simple holder for a test case: a supplier that yields a {@link File},
     * a function that produces the expected URL string for that file, and a
     * human readable description.
     */
    private static class ConversionTestData {

        final java.util.function.Supplier<File> fileSupplier;

        final java.util.function.Function<File, String> expectedUrlProvider;

        final String description;

        ConversionTestData(java.util.function.Supplier<File> fileSupplier, java.util.function.Function<File, String> expectedUrlProvider, String description) {
            this.fileSupplier = fileSupplier;
            this.expectedUrlProvider = expectedUrlProvider;
            this.description = description;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure all temporary files created during a test are removed.
        for (File f : cleanupList) {
            // For safety, attempt deletion even if the file does not exist.
            if (f != null && f.exists()) {
                f.delete();
            }
        }
        cleanupList.clear();
    }

    /**
     * Provides a stream of {@link File} instances together with the expected URL
     * string representation. The files are created on‑the‑fly (when possible) so
     * that the test does not depend on any pre‑existing files on the host system.
     */
    private static Stream<ConversionTestData> successfulConversionProvider() throws Exception {
        return Stream.of(// regular existing file (created as a temporary file)
        new ConversionTestData(() -> {
            try {
                File f = File.createTempFile("regular", ".txt");
                f.deleteOnExit();
                return f;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "A regular existing file should be converted to a well‑formed URL."), // Windows absolute path – we do not need the file to exist
        new ConversionTestData(() -> new File("C:\\Windows\\system32\\drivers\\etc\\hosts"), file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "Windows absolute path should be transformed into a URL with forward slashes."), // Relative path – resolved to absolute URL
        new ConversionTestData(() -> new File("relative/path/to/file.txt"), file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "Relative path should be resolved to an absolute URL."), // Non‑existent file – conversion must still succeed
        new ConversionTestData(() -> new File("/tmp/does_not_exist_12345.txt"), file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "A non‑existent file should still be converted to a well‑formed file URL."), // Path containing spaces
        new ConversionTestData(() -> {
            try {
                File f = new File(System.getProperty("java.io.tmpdir"), "file with spaces.txt");
                // create the file so that it exists on the filesystem
                f.createNewFile();
                f.deleteOnExit();
                return f;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "Spaces must be percent‑encoded as %20."), // Path containing characters that need encoding (# and ?)
        new ConversionTestData(() -> {
            try {
                File f = new File(System.getProperty("java.io.tmpdir"), "file#1?.txt");
                f.createNewFile();
                f.deleteOnExit();
                return f;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "Illegal URL characters must be percent‑encoded."), // Unicode characters in the path
        new ConversionTestData(() -> {
            try {
                File f = new File(System.getProperty("java.io.tmpdir"), "файл.txt");
                f.createNewFile();
                f.deleteOnExit();
                return f;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "Unicode characters must be UTF‑8 encoded and percent‑encoded."), // UNC path (Windows) – we construct the string directly
        new ConversionTestData(() -> new File("\\\\server\\share\\folder\\file.txt"), file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "UNC path should become a file URL with host component."), // Directory conversion – URL must end with a trailing slash
        new ConversionTestData(() -> {
            File dir = new File(System.getProperty("java.io.tmpdir"));
            return dir;
        }, file -> {
            try {
                return file.toURI().toURL().toString();
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }, "Directory URL should end with a trailing slash."));
    }

    /**
     * Verifies that {@link FileUtil#fileToURL(File)} returns the same URL as the
     * standard {@code File.toURI().toURL()} conversion for a regular file.
     */
    @Test
    void fileToURL_convertsFileToURL() throws IOException {
        // Create a temporary file that will be automatically removed in teardown.
        File tempFile = File.createTempFile("fileUtilTest", ".tmp");
        cleanupList.add(tempFile);
        // The method under test.
        URL actualUrl = FileUtil.fileToURL(tempFile);
        // Expected URL using the JDK's own conversion.
        URL expectedUrl = tempFile.toURI().toURL();
        assertEquals(expectedUrl, actualUrl, "FileUtil.fileToURL should return the same URL as File.toURI().toURL()");
    }

    /**
     * Ensures that passing {@code null} to {@link FileUtil#fileToURL(File)} results
     * in a {@link NullPointerException}. The method does not guard against null,
     * so the NPE is expected.
     */
    @Test
    void fileToURL_nullFile_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> FileUtil.fileToURL(null), "Calling fileToURL with a null argument should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void fileToURL_successfulConversions(ConversionTestData data) throws Exception {
        // Obtain (or create) the file for this case.
        File file = data.fileSupplier.get();
        // Register for cleanup if we created a temporary file.
        if (file.getName().contains("tmp") && file.isFile()) {
            cleanupList.add(file);
        }
        // Act
        URL actual = FileUtil.fileToURL(file);
        String actualStr = actual.toString();
        // Expected URL derived from the JDK conversion (identical to the method's logic)
        String expectedStr = data.expectedUrlProvider.apply(file);
        assertEquals(expectedStr, actualStr, "fileToURL should produce the same URL as File.toURI().toURL() for: " + data.description);
    }

    /**
     * Simulates a {@link MalformedURLException} being thrown from the underlying
     * {@code File.toURI().toURL()} call. The method must wrap it into a
     * {@link RuntimeException} preserving the original exception as the cause.
     */
    @Test
    void fileToURL_malformedUrl_isWrappedInRuntimeException(@Mock File mockedFile, @Mock URI mockedUri) throws Exception {
        // Arrange – stub toURI() to return a mocked URI whose toURL() throws MUE.
        when(mockedFile.toURI()).thenReturn(mockedUri);
        MalformedURLException cause = new MalformedURLException("bad URL");
        when(mockedUri.toURL()).thenThrow(cause);
        // Ensure toString() returns something identifiable for the assertion message.
        when(mockedFile.toString()).thenReturn("mockedFile");
        // Act & Assert
        RuntimeException re = assertThrows(RuntimeException.class, () -> FileUtil.fileToURL(mockedFile), "Method should wrap MalformedURLException in a RuntimeException");
        assertTrue(re.getMessage().contains("Unexpected exception on file [mockedFile]"), "Exception message must contain the file's toString() value.");
        assertSame(cause, re.getCause(), "The original MalformedURLException must be set as the cause.");
    }

    /**
     * Verifies that a {@link SecurityException} thrown from {@code File.toURI()}
     * propagates unchanged because {@code fileToURL} only catches
     * {@link MalformedURLException}.
     */
    @Test
    void fileToURL_securityException_isPropagated(@Mock File mockedFile) {
        // Arrange – make toURI() throw SecurityException.
        SecurityException cause = new SecurityException("access denied");
        when(mockedFile.toURI()).thenThrow(cause);
        // Act & Assert
        SecurityException thrown = assertThrows(SecurityException.class, () -> FileUtil.fileToURL(mockedFile), "SecurityException should be propagated without wrapping");
        assertSame(cause, thrown, "The same SecurityException instance must be re‑thrown.");
    }
}