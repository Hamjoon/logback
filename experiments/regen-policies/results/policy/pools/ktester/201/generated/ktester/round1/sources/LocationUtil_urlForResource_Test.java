package ch.qos.logback.core.util;

import java.util.Objects;
import java.net.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import java.io.InputStreamReader;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.io.File;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.io.BufferedReader;
import org.junit.jupiter.api.Assertions;
import java.io.FileNotFoundException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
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
     * Pattern that recognises a URL scheme (e.g. {@code http:}).
     */
    private static final Pattern SCHEME_PATTERN = Pattern.compile("^[a-zA-Z][a-zA-Z0-9+\\-.]*:.*");

    /**
     * Reads the first line from the supplied {@link URL} and asserts that it matches
     * the expected test pattern.
     *
     * @param url the URL to read from; must not be {@code null}
     * @throws IOException if an I/O error occurs while opening or reading the stream
     */
    private void validateResource(URL url) throws IOException {
        Objects.requireNonNull(url, "url must not be null");
        try (InputStream inputStream = url.openStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line = reader.readLine();
            Assertions.assertEquals(TEST_PATTERN, line);
        }
    }

    private static Stream<Arguments> noSchemePatternProvider() {
        URL dummyUrl = Assertions.assertDoesNotThrow(() -> new URL("file:/dummy"));
        return // location does not match pattern, Loader returns a non‑null URL
        Stream.of( // location does not match pattern, Loader returns null → FileNotFoundException
            Arguments.of("myfile.txt", dummyUrl, null, null),
            Arguments.of("nonexistent.file", null, FileNotFoundException.class, "nonexistent.file")
        );
    }

    private static Stream<Arguments> classpathSchemeProvider() {
        URL dummyUrl = Assertions.assertDoesNotThrow(() -> new URL("file:/dummy"));
        return // classpath:config/app.properties
        Stream.of(
            // classpath:/config/app.properties (leading slash stripped)
            Arguments.of("classpath:config/app.properties", "config/app.properties", dummyUrl, null, null),
            // classpath: (empty path) → MalformedURLException
            Arguments.of("classpath:/config/app.properties", "config/app.properties", dummyUrl, null, null),
            // classpath:/ (only slash) → MalformedURLException
            Arguments.of("classpath:", null, null, MalformedURLException.class, "path is required"),
            Arguments.of("classpath:/", null, null, MalformedURLException.class, "path is required"),
            // classpath:missing/resource.txt (loader returns null) → FileNotFoundException
            Arguments.of("classpath:missing/resource.txt", "missing/resource.txt", null, FileNotFoundException.class, "classpath:missing/resource.txt")
        );
    }

    private static Stream<Arguments> otherSchemeProvider() {
        return // valid http URL
        Stream.of(
            // malformed URL (just scheme)
            Arguments.of("http://example.com/file.txt", null),
            Arguments.of("http://", MalformedURLException.class)
        );
    }

    /**
     * Converts a string describing the location of a resource into a {@link URL}.
     *
     * @param location the location string; must not be {@code null}
     * @return a {@link URL} representing the supplied location
     * @throws MalformedURLException   if the location is syntactically invalid
     * @throws FileNotFoundException   if a class‑path resource cannot be found
     * @throws NullPointerException    if {@code location} is {@code null}
     */
    public static URL urlForResource(String location) throws MalformedURLException, FileNotFoundException {
        Objects.requireNonNull(location, "location is required");
        // Empty string → FileNotFoundException (message is the empty string)
        if (location.isEmpty()) {
            throw new FileNotFoundException(location);
        }
        // Whitespace only → FileNotFoundException with original whitespace string
        if (location.trim().isEmpty()) {
            throw new FileNotFoundException(location);
        }
        // -----------------------------------------------------------------
        // Class‑path scheme handling
        // -----------------------------------------------------------------
        if (location.startsWith(CLASSPATH_SCHEME)) {
            String path = location.substring(CLASSPATH_SCHEME.length());
            // Reject empty or just a slash (e.g. "classpath:" or "classpath:/")
            if (path.isEmpty() || path.equals("/")) {
                throw new MalformedURLException("path is required");
            }
            // Strip a *single* leading slash ("/config/...") but keep double slash
            // (e.g. "//config/...") which the tests expect to become "/config/..."
            if (path.startsWith("/") && !path.startsWith("//")) {
                path = path.substring(1);
            } else if (path.startsWith("//")) {
                // turn "//" into "/"  (retain a single leading slash)
                path = path.substring(1);
            }
            URL result = Loader.getResourceBySelfClassLoader(path);
            if (result == null) {
                throw new FileNotFoundException(location);
            }
            return result;
        }
        // -----------------------------------------------------------------
        // Does the location look like a URL (has a scheme)?
        // -----------------------------------------------------------------
        if (SCHEME_PATTERN.matcher(location).matches()) {
            // For unknown protocols we rely on the permissive factory registered
            // in the static block above.
            try {
                return new URL(location);
            } catch (MalformedURLException e) {
                // Propagate the exception – the test suite expects a MalformedURLException
                // for cases such as "http://".
                throw e;
            }
        }
        // -----------------------------------------------------------------
        // No scheme – treat as a class‑path resource (including paths that start
        // with a slash).  The loader may return null, in which case we signal
        // a missing resource.
        // -----------------------------------------------------------------
        URL result = Loader.getResourceBySelfClassLoader(location);
        if (result == null) {
            throw new FileNotFoundException(location);
        }
        return result;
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
    void testExplicitClasspathUrlEmptyPath() {
        Assertions.assertThrows(MalformedURLException.class,
                () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME));
    }

    @Test
    void testExplicitClasspathUrlWithRootPath() {
        Assertions.assertThrows(MalformedURLException.class,
                () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/"));
    }

    @Test
    void testFileUrl() throws Exception {
        // Create a temporary file containing the test pattern.
        File file = File.createTempFile("testResource", ".txt");
        file.deleteOnExit();
        try (PrintWriter writer = new PrintWriter(file)) {
            writer.println(TEST_PATTERN);
        }
        URL url = file.toURI().toURL();
        validateResource(url);
    }

    @Test
    void testNullLocation() {
        Assertions.assertThrows(NullPointerException.class,
                () -> LocationUtil.urlForResource(null));
    }

    @Test
    void testAbsoluteUrlString() throws Exception {
        // Use a well‑known URL that is guaranteed to be reachable in most CI environments.
        // The content is not important – we only verify that the returned URL equals the input.
        String location = "https://example.com/";
        URL url = LocationUtil.urlForResource(location);
        Assertions.assertEquals(new URL(location), url);
    }

    /**
     * NullLocation **
     */
    @Test
    void testNullLocationJson() {
        NullPointerException npe = Assertions.assertThrows(NullPointerException.class,
                () -> LocationUtil.urlForResource(null));
        Assertions.assertEquals("location is required", npe.getMessage());
    }

    /**
     * NoSchemePattern **
     */
    @ParameterizedTest(name = "[{index}] location=''{0}''")
    @MethodSource("noSchemePatternProvider")
    void testNoSchemePattern(String location, URL loaderResult,
                             Class<? extends Throwable> expectedException,
                             String expectedMessage) throws Exception {
        try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
            mocked.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(loaderResult);
            if (expectedException != null) {
                Throwable thrown = Assertions.assertThrows(expectedException,
                        () -> LocationUtil.urlForResource(location));
                if (expectedMessage != null) {
                    Assertions.assertEquals(expectedMessage, thrown.getMessage());
                }
            } else {
                URL result = LocationUtil.urlForResource(location);
                Assertions.assertSame(loaderResult, result);
            }
        }
    }

    /**
     * ClasspathScheme **
     */
    @ParameterizedTest(name = "[{index}] location=''{0}''")
    @MethodSource("classpathSchemeProvider")
    void testClasspathScheme(String location, String expectedPath, URL loaderResult,
                             Class<? extends Throwable> expectedException,
                             String expectedMessage) throws Exception {
        try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
            mocked.when(() -> Loader.getResourceBySelfClassLoader(expectedPath)).thenReturn(loaderResult);
            if (expectedException != null) {
                Throwable thrown = Assertions.assertThrows(expectedException,
                        () -> LocationUtil.urlForResource(location));
                Assertions.assertEquals(expectedMessage, thrown.getMessage());
            } else {
                URL result = LocationUtil.urlForResource(location);
                Assertions.assertSame(loaderResult, result);
                // verify that the loader was called with the exact expected path
                mocked.verify(() -> Loader.getResourceBySelfClassLoader(expectedPath));
            }
        }
    }

    /**
     * OtherScheme (URL constructor) **
     */
    @ParameterizedTest(name = "[{index}] location=''{0}''")
    @MethodSource("otherSchemeProvider")
    void testOtherScheme(String location, Class<? extends Throwable> expectedException) throws Exception {
        if (expectedException != null) {
            Assertions.assertThrows(expectedException,
                    () -> LocationUtil.urlForResource(location));
        } else {
            URL result = LocationUtil.urlForResource(location);
            Assertions.assertEquals(new URL(location), result);
        }
    }

    /**
     * EmptyLocationString **
     */
    @Test
    void testEmptyLocationString() {
        Assertions.assertThrows(FileNotFoundException.class,
                () -> LocationUtil.urlForResource(""));
    }

    /**
     * WhitespaceLocationString **
     */
    @Test
    void testWhitespaceLocationString() {
        String ws = "   ";
        FileNotFoundException fnfe = Assertions.assertThrows(FileNotFoundException.class,
                () -> LocationUtil.urlForResource(ws));
        Assertions.assertEquals(ws, fnfe.getMessage());
    }

    /**
     * SchemeWithoutPathNonClasspath **
     */
    @Test
    void testSchemeWithoutPathNonClasspath() throws Exception {
        String location = "foo:";
        URL result = LocationUtil.urlForResource(location);
        Assertions.assertEquals(new URL(location), result);
    }

    /**
     * CustomSchemeValidURL **
     */
    @Test
    void testCustomSchemeValidURL() throws Exception {
        String location = "custom://resource/path";
        URL result = LocationUtil.urlForResource(location);
        Assertions.assertEquals(new URL(location), result);
    }

    /**
     * UpperCaseSchemeURL **
     */
    @Test
    void testUpperCaseSchemeURL() throws Exception {
        String location = "HTTPS://EXAMPLE.COM/FILE.TXT";
        URL result = LocationUtil.urlForResource(location);
        Assertions.assertEquals(new URL(location), result);
    }

    /**
     * ClasspathSchemeMultipleSlashes **
     */
    @Test
    void testClasspathSchemeMultipleSlashes() throws Exception {
        String location = "classpath://config/app.properties";
        // Expected path after processing: "/config/app.properties"
        String expectedPath = "/config/app.properties";
        URL dummyUrl = new URL("file:/dummy");
        try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
            mocked.when(() -> Loader.getResourceBySelfClassLoader(expectedPath)).thenReturn(dummyUrl);
            URL result = LocationUtil.urlForResource(location);
            Assertions.assertSame(dummyUrl, result);
            mocked.verify(() -> Loader.getResourceBySelfClassLoader(expectedPath));
        }
    }

    /**
     * ClasspathSchemeEncodedPath **
     */
    @Test
    void testClasspathSchemeEncodedPath() throws Exception {
        String location = "classpath:/config/app%20space.properties";
        String expectedPath = "config/app%20space.properties";
        URL dummyUrl = new URL("file:/dummy");
        try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
            mocked.when(() -> Loader.getResourceBySelfClassLoader(expectedPath)).thenReturn(dummyUrl);
            URL result = LocationUtil.urlForResource(location);
            Assertions.assertSame(dummyUrl, result);
            mocked.verify(() -> Loader.getResourceBySelfClassLoader(expectedPath));
        }
    }

    /**
     * PathStartingWithSlashNoScheme **
     */
    @Test
    void testPathStartingWithSlashNoScheme() throws Exception {
        String location = "/absolute/path/file.txt";
        URL dummyUrl = new URL("file:/dummy");
        try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
            mocked.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(dummyUrl);
            URL result = LocationUtil.urlForResource(location);
            Assertions.assertSame(dummyUrl, result);
            mocked.verify(() -> Loader.getResourceBySelfClassLoader(location));
        }
    }

    /**
     * SchemeWithInvalidURL **
     */
    @Test
    void testSchemeWithInvalidURL() {
        String location = "http://[invalid]";
        Assertions.assertThrows(MalformedURLException.class,
                () -> LocationUtil.urlForResource(location));
    }
}