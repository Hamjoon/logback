package ch.qos.logback.core.util;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import static org.junit.jupiter.api.Assertions.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
// import java.io.UnsupportedOperationException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocationUtil_urlForResource_Test {

    private static final String TEST_CLASSPATH_RESOURCE = "util/testResource.txt";

    private static final String TEST_PATTERN = "TEST RESOURCE";

    /**
     * Scheme prefix used for class‑path resources.
     */
    public static final String CLASSPATH_SCHEME = "classpath:";

    /**
     * Reads the first line from the supplied {@link URL} and asserts that it
     * matches {@link #TEST_PATTERN}.
     */
    private void validateResource(URL url) throws IOException {
        try (InputStream is = url.openStream();
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is))) {
            String line = reader.readLine();
            assertEquals(TEST_PATTERN, line);
        }
    }

    private static Stream<Arguments> nonSchemeLocationProvider() throws MalformedURLException {
        // Existing resource – Loader returns a valid URL
        // Missing resource – Loader returns null → FileNotFoundException
        return Stream.of(Arguments.of("relative/path/to/resource.txt", new URL("file:/mocked/relative/path/to/resource.txt"), null), Arguments.of("missing/resource.txt", null, FileNotFoundException.class));
    }

    private static Stream<Arguments> classpathSchemeValidPathProvider() throws MalformedURLException {
        // Leading slash – should be stripped
        // No leading slash
        // Resource not found → FileNotFoundException (original location preserved)
        return Stream.of(Arguments.of(CLASSPATH_SCHEME + "/config/app.properties", new URL("file:/mocked/config/app.properties"), null), Arguments.of(CLASSPATH_SCHEME + "config/app.properties", new URL("file:/mocked/config/app.properties"), null), Arguments.of(CLASSPATH_SCHEME + "nonexistent/file.txt", null, FileNotFoundException.class));
    }

    private static Stream<String> malformedUrlProvider() {
        // Various malformed URL strings
        return Stream.of(// missing authority/path
        "http://", // only one slash
        "http:/example.com", // duplicate entry (kept for clarity)
        "http:/example.com", // invalid port
        "http://example.com:99999", // space in host
        "http://exa mple.com", // unknown scheme with no authority
        "unknownscheme://", // malformed authority
        "http://:bad_url");
    }

    private static Stream<Arguments> emptyStringLocationProvider() throws MalformedURLException {
        // Loader returns a URL
        // Loader returns null → FileNotFoundException (message is empty string)
        return Stream.of(Arguments.of("", new URL("file:/mocked/empty.txt"), null), Arguments.of("", null, FileNotFoundException.class));
    }

    private static Stream<Arguments> whitespaceLocationProvider() throws MalformedURLException {
        // Loader returns a URL
        // Loader returns null → FileNotFoundException preserving whitespace
        return Stream.of(Arguments.of("   ", new URL("file:/mocked/whitespace.txt"), null), Arguments.of("   ", null, FileNotFoundException.class));
    }

    private static Stream<Arguments> leadingSpaceLocationProvider() throws MalformedURLException {
        // Loader returns a URL
        // Loader returns null → FileNotFoundException preserving the leading space
        return Stream.of(Arguments.of(" http://example.com", new URL("file:/mocked/leadingSpace.txt"), null), Arguments.of(" http://example.com", null, FileNotFoundException.class));
    }

    @Test
    void testImplicitClasspathUrl() throws Exception {
        URL url = LocationUtil.urlForResource(TEST_CLASSPATH_RESOURCE);
        validateResource(url);
    }

    @Test
    void testExplicitClasspathUrl() throws Exception {
        URL url = LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + TEST_CLASSPATH_RESOURCE);
        validateResource(url);
    }

    @Test
    void testExplicitClasspathUrlWithLeadingSlash() throws Exception {
        URL url = LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/" + TEST_CLASSPATH_RESOURCE);
        validateResource(url);
    }

    @Test
    void testFileUrl() throws Exception {
        var tempFile = java.nio.file.Files.createTempFile("logback-test-", ".txt");
        java.nio.file.Files.writeString(tempFile, TEST_PATTERN + System.lineSeparator());
        tempFile.toFile().deleteOnExit();
        URL url = tempFile.toUri().toURL();
        validateResource(url);
    }

    @Test
    void testNullLocationThrowsNPE() {
        NullPointerException npe = assertThrows(NullPointerException.class, () -> LocationUtil.urlForResource(null));
        assertEquals("location is required", npe.getMessage());
    }

    @Test
    void testExplicitClasspathUrlEmptyPathThrowsMalformedURLException() {
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME));
    }

    @Test
    void testExplicitClasspathUrlRootPathThrowsMalformedURLException() {
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/"));
    }

    @Test
    void testNonExistingResourceThrowsFileNotFoundException() {
        String bogus = "this/resource/does/not/exist.txt";
        assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(bogus));
    }

    @Test
    void testMalformedUrlThrowsMalformedURLException() {
        String malformed = "http://:bad_url";
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(malformed));
    }

    @ParameterizedTest(name = "[{index}] location=''{0}'' → {2}")
    @MethodSource("nonSchemeLocationProvider")
    void testNonSchemeLocation(String location, URL mockedUrl, Class<? extends Throwable> expectedException) {
        final URL finalMockedUrl = mockedUrl;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(finalMockedUrl);
            if (expectedException != null) {
                assertThrows(expectedException, () -> LocationUtil.urlForResource(location), "Expected exception for location: " + location);
            } else {
                URL result = assertDoesNotThrow(() -> LocationUtil.urlForResource(location));
                assertEquals(finalMockedUrl, result, "Returned URL should match the mocked Loader URL");
            }
        }
    }

    @ParameterizedTest(name = "[{index}] location=''{0}'' → {2}")
    @MethodSource("classpathSchemeValidPathProvider")
    void testClasspathSchemeValidPath(String location, URL mockedUrl, Class<? extends Throwable> expectedException) {
        // Strip the scheme before we set up the mock expectation
        String path = location.substring(LocationUtil.CLASSPATH_SCHEME.length());
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        final String finalPath = path;
        final URL finalMockedUrl = mockedUrl;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(finalPath)).thenReturn(finalMockedUrl);
            if (expectedException != null) {
                assertThrows(expectedException, () -> LocationUtil.urlForResource(location), "Expected exception for location: " + location);
            } else {
                URL result = assertDoesNotThrow(() -> LocationUtil.urlForResource(location));
                assertEquals(finalMockedUrl, result, "Returned URL should match the mocked Loader URL");
            }
        }
    }

    @Test
    void testValidHttpUrl() throws Exception {
        String location = "http://example.com/resource.txt";
        URL result = LocationUtil.urlForResource(location);
        assertEquals(new URL(location), result);
    }

    @Test
    void testUnsupportedFtpUrl() throws Exception {
        String location = "ftp://example.com/file.txt";
        URL result = LocationUtil.urlForResource(location);
        assertEquals(new URL(location), result);
    }

    @Test
    void testCustomSchemeUrl() throws Exception {
        String location = "customscheme://host/resource";
        URL result = LocationUtil.urlForResource(location);
        assertEquals(new URL(location), result);
    }

    @Test
    void testFileSchemeNoPath() throws Exception {
        String location = "file:";
        URL result = LocationUtil.urlForResource(location);
        assertEquals(new URL(location), result);
    }

    @ParameterizedTest(name = "[{index}] malformed location=''{0}''")
    @MethodSource("malformedUrlProvider")
    void testMalformedUrls(String location) {
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(location), "Expected MalformedURLException for location: " + location);
    }

    @ParameterizedTest(name = "[{index}] empty location → {2}")
    @MethodSource("emptyStringLocationProvider")
    void testEmptyStringLocation(String location, URL mockedUrl, Class<? extends Throwable> expectedException) {
        final URL finalMockedUrl = mockedUrl;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(finalMockedUrl);
            if (expectedException != null) {
                assertThrows(expectedException, () -> LocationUtil.urlForResource(location), "Expected exception for empty location");
            } else {
                URL result = assertDoesNotThrow(() -> LocationUtil.urlForResource(location));
                assertEquals(finalMockedUrl, result);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] whitespace location=''{0}'' → {2}")
    @MethodSource("whitespaceLocationProvider")
    void testWhitespaceOnlyLocation(String location, URL mockedUrl, Class<? extends Throwable> expectedException) {
        final URL finalMockedUrl = mockedUrl;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(finalMockedUrl);
            if (expectedException != null) {
                assertThrows(expectedException, () -> LocationUtil.urlForResource(location), "Expected exception for whitespace location");
            } else {
                URL result = assertDoesNotThrow(() -> LocationUtil.urlForResource(location));
                assertEquals(finalMockedUrl, result);
            }
        }
    }

    @ParameterizedTest(name = "[{index}] leading‑space location=''{0}'' → {2}")
    @MethodSource("leadingSpaceLocationProvider")
    void testLocationWithLeadingSpace(String location, URL mockedUrl, Class<? extends Throwable> expectedException) {
        final URL finalMockedUrl = mockedUrl;
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(finalMockedUrl);
            if (expectedException != null) {
                assertThrows(expectedException, () -> LocationUtil.urlForResource(location), "Expected exception for leading‑space location");
            } else {
                URL result = assertDoesNotThrow(() -> LocationUtil.urlForResource(location));
                assertEquals(finalMockedUrl, result);
            }
        }
    }

    @Test
    void testClasspathSchemePathOnlySpacesThrowsFileNotFoundException() {
        String location = LocationUtil.CLASSPATH_SCHEME + "   ";
        // after stripping scheme
        String path = "   ";
        try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(path)).thenReturn(null);
            FileNotFoundException fnfe = assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(location));
            assertEquals(location, fnfe.getMessage(), "Exception message must preserve the original location string");
        }
    }
}