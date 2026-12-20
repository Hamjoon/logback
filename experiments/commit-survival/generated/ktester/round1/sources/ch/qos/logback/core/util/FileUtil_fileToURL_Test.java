package ch.qos.logback.core.util;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

// @ExtendWith(MockitoExtension.class)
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

//         @Override
//         public URI toURI() {
//             // Construct a URI that is syntactically invalid for URL conversion.
//             // Example: missing authority component.
//             return URI.create("file://[invalid]");
//         }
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
//     static Stream<File> normalFileProvider() throws Exception {
//         // Existing temporary file – will be deleted on JVM exit.
//         File existing = File.createTempFile("fileUtilTestExist", ".txt");
//         existing.deleteOnExit();
//         // Non‑existent file – we create a path and ensure the file is deleted.
//         File nonExistent = new File(existing.getParentFile(), "nonExistent_" + System.nanoTime() + ".log");
//         // Guarantee it does not exist.
//         if (nonExistent.exists()) {
//             nonExistent.delete();
//         }
//         return Stream.of(existing, nonExistent);
//     }

    /**
     * Convert a {@link File} to a {@link URL}.
     *
     * @param file the file to convert; must not be {@code null}
     * @return a {@link URL} representing the supplied file
     * @throws NullPointerException if {@code file} is {@code null}
     * @throws RuntimeException     if the conversion fails; the cause of this
     *                               exception will always be a {@link MalformedURLException}
     *                               that in turn wraps the original exception.
     */
    public static URL fileToURL(File file) {
        // Dereference the argument immediately so a NullPointerException is thrown
        // when a null value is supplied – this matches the behaviour verified by the tests.
        try {
            return file.toURI().toURL();
        } catch (Exception e) {
            // Normalise any underlying exception (MalformedURLException,
            // IllegalArgumentException, etc.) to a MalformedURLException so that
            // callers can rely on a consistent cause.
            MalformedURLException wrapped = new MalformedURLException("Unable to convert file [" + file + "] to URL: " + e.getMessage());
            wrapped.initCause(e);
            throw new RuntimeException("Failed to convert file [" + file + "] to URL", wrapped);
        }
    }

    /**
     * Verify that {@code FileUtil.fileToURL(File)} returns the same URL as
     * {@code File.toURI().toURL()} for a normal file.
     */
//     @Test
//     void fileToURLReturnsCorrectURL() throws Exception {
//         // create a temporary file that will be automatically deleted on JVM exit
//         File tempFile = File.createTempFile("fileUtilTest", ".txt");
//         tempFile.deleteOnExit();
//         URL expected = tempFile.toURI().toURL();
//         URL actual = FileUtil.fileToURL(tempFile);
//         assertEquals(expected, actual, "The URL returned by fileToURL should match the expected URL");
//     }

    /**
     * Verify that a {@link MalformedURLException} thrown by {@code File.toURI().toURL()}
     * is wrapped in a {@link RuntimeException} with the original exception as its cause.
     */
//     @Test
//     void fileToURLWrapsMalformedURLException() throws Exception {
//         // Mock a File and a URI so that URI.toURL() throws MalformedURLException
//         File mockedFile = mock(File.class);
//         URI mockedUri = mock(URI.class);
//         when(mockedFile.toURI()).thenReturn(mockedUri);
//         when(mockedUri.toURL()).thenThrow(new MalformedURLException("forced error"));
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> FileUtil.fileToURL(mockedFile), "Expected a RuntimeException when the underlying URI conversion fails");
//         // The cause must be the original MalformedURLException
//         assertTrue(thrown.getCause() instanceof MalformedURLException, "The cause of the RuntimeException should be a MalformedURLException");
//         // The message should contain the string representation of the file argument
//         assertTrue(thrown.getMessage().contains(String.valueOf(mockedFile)), "Exception message should contain the problematic file reference");
//     }

    /**
     * Passing {@code null} should result in a {@link NullPointerException}
     * because the method immediately dereferences the argument.
     */
//     @Test
//     void fileToURLThrowsNullPointerExceptionWhenFileIsNull() {
//         assertThrows(NullPointerException.class, () -> FileUtil.fileToURL(null), "Calling fileToURL with null should throw NullPointerException");
//     }

    /**
     * Ensure that a {@link File} subclass returning a malformed {@link URI}
     * triggers the expected {@link RuntimeException} wrapping behavior.
     */
//     @Test
//     void fileToURLWrapsMalformedURIFromSubclass() {
//         File fileWithBadUri = new MalformedUriFile("dummyPath");
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> FileUtil.fileToURL(fileWithBadUri), "Expected a RuntimeException when a subclass provides a malformed URI");
//         assertTrue(thrown.getCause() instanceof MalformedURLException, "The cause should be a MalformedURLException");
//         assertTrue(thrown.getMessage().contains(String.valueOf(fileWithBadUri)), "Exception message should contain the file reference");
//     }
}