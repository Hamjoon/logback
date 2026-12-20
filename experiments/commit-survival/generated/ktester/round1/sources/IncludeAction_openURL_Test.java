package ch.qos.logback.core.joran.action;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Method;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IncludeAction_openURL_Test {

    private IncludeAction includeAction;

    // holds the temporary file for the success test
    private Path tempFile;

    // reference to the stream returned by openURL
    private InputStream openedStream;

    @BeforeEach
    void setupBeforeEach() {
        includeAction = new IncludeAction();
        openedStream = null;
        tempFile = null;
        includeAction = new IncludeAction();
        openedStream = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream if it was opened.
        if (openedStream != null) {
            openedStream.close();
        }
        // Delete the temporary file created for the success scenario.
        if (tempFile != null) {
            Files.deleteIfExists(tempFile);
        }
        if (openedStream != null) {
            openedStream.close();
        }
    }

    /**
     * Creates a {@link URL} whose {@code openConnection()} returns a {@link URLConnection}
     *  that supplies the given {@code InputStream} (or throws the supplied exception).
     */
    private static URL createUrl(final InputStream stream, final IOException ioException, final RuntimeException runtimeException) throws MalformedURLException {
        return new URL("http", "example.com", -1, "/test", new URLStreamHandler() {

            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {

                    @Override
                    public void connect() throws IOException {
                        // No real connection needed.
                    }

                    @Override
                    public InputStream getInputStream() throws IOException {
                        if (runtimeException != null) {
                            throw runtimeException;
                        }
                        if (ioException != null) {
                            throw ioException;
                        }
                        return stream;
                    }
                };
            }
        });
    }

    /**
     * Successful opening – returns a non‑null stream containing "data".
     */
    private static Stream<Arguments> successfulStreamProvider() throws Exception {
        InputStream dataStream = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        URL url = createUrl(dataStream, null, null);
        return Stream.of(Arguments.of(url, "data"));
    }

    /**
     * IOException case – openStream throws IOException.
     */
    private static Stream<Arguments> ioExceptionProvider() throws Exception {
        IOException ioEx = new IOException("simulated failure");
        URL url = createUrl(null, ioEx, null);
        return Stream.of(Arguments.of(url, "http://example.com/fail.txt"));
    }

    /**
     * openStream returns null without throwing.
     */
    private static Stream<Arguments> nullStreamProvider() throws Exception {
        URL url = createUrl(null, null, null);
        return Stream.of(Arguments.of(url));
    }

    /**
     * SecurityException propagation case.
     */
    private static Stream<Arguments> securityExceptionProvider() throws Exception {
        RuntimeException secEx = new SecurityException("access denied");
        URL url = createUrl(null, null, secEx);
        return Stream.of(Arguments.of(url));
    }

    @Test
    void openURL_successfulOpen_returnsInputStream() throws IOException {
        // GIVEN: a temporary file with known content and a URL that points to it.
        String content = "Logback test content";
        tempFile = Files.createTempFile("includeActionTest", ".txt");
        Files.writeString(tempFile, content);
        URL fileUrl = tempFile.toUri().toURL();
        // WHEN: openURL is invoked with the file URL.
        openedStream = includeAction.openURL(fileUrl);
        // THEN: a non‑null InputStream is returned and its content matches the file.
        Assertions.assertNotNull(openedStream, "openURL should return a non‑null InputStream for an existing file");
        String readBack = new String(openedStream.readAllBytes());
        Assertions.assertEquals(content, readBack, "The InputStream should contain the file's original content");
    }

    @Test
    void openURL_nonExistentFile_returnsNull() throws IOException {
        // GIVEN: a URL that points to a non‑existent file.
        Path nonExistent = Path.of("nonexistent_" + System.nanoTime() + ".txt");
        URL missingUrl = nonExistent.toUri().toURL();
        // WHEN: openURL is invoked with the missing file URL.
        openedStream = includeAction.openURL(missingUrl);
        // THEN: the method handles the IOException internally and returns null.
        Assertions.assertNull(openedStream, "openURL should return null when the URL cannot be opened");
    }

    @Test
    void openURL_malformedURL_returnsNull() throws Exception {
        // GIVEN: a malformed URL (unsupported protocol) that will cause an IOException.
        URL malformedUrl = new URL("file:/this/path/does/not/exist/and/is/invalid");
        // WHEN: openURL is called.
        openedStream = includeAction.openURL(malformedUrl);
        // THEN: the method returns null because opening the stream fails.
        Assertions.assertNull(openedStream, "openURL should return null for a malformed or inaccessible URL");
    }

    @ParameterizedTest(name = "[{index}] openURL returns stream with expected content")
    @MethodSource("successfulStreamProvider")
    void openURL_successfulStreamOpening(URL url, String expectedContent) throws IOException {
        // WHEN
        openedStream = includeAction.openURL(url);
        // THEN
        Assertions.assertNotNull(openedStream, "Expected a non‑null InputStream");
        String actual = new String(openedStream.readAllBytes(), StandardCharsets.UTF_8);
        Assertions.assertEquals(expectedContent, actual, "The InputStream should contain the expected payload");
        // No warning is emitted – cannot verify directly because optionalWarning is private.
    }

    @ParameterizedTest(name = "[{index}] openURL handles IOException and returns null")
    @MethodSource("ioExceptionProvider")
    void openURL_IOExceptionHandling(URL url, String urlString) {
        // WHEN
        openedStream = includeAction.openURL(url);
        // THEN
        Assertions.assertNull(openedStream, "When an IOException occurs, openURL should return null");
        // The method is expected to call optionalWarning with a message containing the URL.
        // Direct verification of the private method is not possible with plain Mockito;
        // we rely on the contract documented in the source code.
    }

    @Test
    @DisplayName("openURL – null URL argument should throw NullPointerException")
    void openURL_nullUrl_throwsNPE() {
        Assertions.assertThrows(NullPointerException.class, () -> includeAction.openURL(null), "Passing a null URL should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] openURL propagates unchecked SecurityException")
    @MethodSource("securityExceptionProvider")
    void openURL_uncheckedSecurityExceptionPropagation(URL url) {
        Assertions.assertThrows(SecurityException.class, () -> includeAction.openURL(url), "SecurityException should propagate unchanged");
    }

    @ParameterizedTest(name = "[{index}] openURL returns null when openStream returns null")
    @MethodSource("nullStreamProvider")
    void openURL_openStreamReturnsNull(URL url) {
        // WHEN
        openedStream = includeAction.openURL(url);
        // THEN
        Assertions.assertNull(openedStream, "If url.openStream() returns null (no exception), openURL should return null");
        // No optionalWarning should be emitted because the catch block is not executed.
    }
}