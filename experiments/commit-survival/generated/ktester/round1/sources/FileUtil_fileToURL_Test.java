package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileUtil_fileToURL_Test {

    /**
     * Custom {@link File} subclass that deliberately returns a malformed {@link URI}
     * from {@code toURI()}. The malformed URI will cause {@code toURL()} to throw a
     * {@link MalformedURLException}, which the method under test must wrap.
     */
    static class MalformedUriFile extends File {

        MalformedUriFile(String pathname) {
            super(pathname);
        }

        @Override
        public URI toURI() {
            // Construct a URI that is syntactically invalid for URL conversion.
            // Example: missing authority component.
            return URI.create("file://[invalid]");
        }
    }

    /**
     * Parameter provider for normal conversion tests.
     * <p>
     * Returns a stream containing:
     * <ul>
     *   <li>An existing temporary file.</li>
     *   <li>A {@code File} instance that does not exist on the filesystem.</li>
     * </ul>
     */
    static Stream<File> normalFileProvider() throws Exception {
        // Existing temporary file – will be deleted on JVM exit.
        File existing = File.createTempFile("fileUtilTestExist", ".txt");
        existing.deleteOnExit();
        // Non‑existent file – we create a path and ensure the file is deleted.
        File nonExistent = new File(existing.getParentFile(), "nonExistent_" + System.nanoTime() + ".log");
        // Guarantee it does not exist.
        if (nonExistent.exists()) {
            nonExistent.delete();
        }
        return Stream.of(existing, nonExistent);
    }

    /**
     * Verify that {@code FileUtil.fileToURL(File)} returns the same URL as
     * {@code File.toURI().toURL()} for a normal file.
     */
    @Test
    void fileToURLReturnsCorrectURL() throws Exception {
        // create a temporary file that will be automatically deleted on JVM exit
        File tempFile = File.createTempFile("fileUtilTest", ".txt");
        tempFile.deleteOnExit();
        URL expected = tempFile.toURI().toURL();
        URL actual = FileUtil.fileToURL(tempFile);
        assertEquals(expected, actual, "The URL returned by fileToURL should match the expected URL");
    }

    /**
     * Verify that a {@link MalformedURLException} thrown by {@code File.toURI().toURL()}
     * is wrapped in a {@link RuntimeException} with the original exception as its cause.
     */
    @Test
    void fileToURLWrapsMalformedURLException() throws Exception {
        // Mock a File and a URI so that URI.toURL() throws MalformedURLException
        File mockedFile = mock(File.class);
        URI mockedUri = mock(URI.class);
        when(mockedFile.toURI()).thenReturn(mockedUri);
        when(mockedUri.toURL()).thenThrow(new MalformedURLException("forced error"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> FileUtil.fileToURL(mockedFile), "Expected a RuntimeException when the underlying URI conversion fails");
        // The cause must be the original MalformedURLException
        assertTrue(thrown.getCause() instanceof MalformedURLException, "The cause of the RuntimeException should be a MalformedURLException");
        // The message should contain the string representation of the file argument
        assertTrue(thrown.getMessage().contains(String.valueOf(mockedFile)), "Exception message should contain the problematic file reference");
    }

    /**
     * Passing {@code null} should result in a {@link NullPointerException}
     * because the method immediately dereferences the argument.
     */
    @Test
    void fileToURLThrowsNullPointerExceptionWhenFileIsNull() {
        assertThrows(NullPointerException.class, () -> FileUtil.fileToURL(null), "Calling fileToURL with null should throw NullPointerException");
    }

    /**
     * Ensure that a {@link File} subclass returning a malformed {@link URI}
     * triggers the expected {@link RuntimeException} wrapping behavior.
     */
    @Test
    void fileToURLWrapsMalformedURIFromSubclass() {
        File fileWithBadUri = new MalformedUriFile("dummyPath");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> FileUtil.fileToURL(fileWithBadUri), "Expected a RuntimeException when a subclass provides a malformed URI");
        assertTrue(thrown.getCause() instanceof MalformedURLException, "The cause should be a MalformedURLException");
        assertTrue(thrown.getMessage().contains(String.valueOf(fileWithBadUri)), "Exception message should contain the file reference");
    }
}
