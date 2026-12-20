package ch.qos.logback.core.util;

import java.util.Objects;
import java.util.regex.Pattern;
import java.io.IOException;
import java.io.FileNotFoundException;

// @ExtendWith(MockitoExtension.class)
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
//     private void validateResource(URL url) throws IOException {
//         Objects.requireNonNull(url, "url must not be null");
//         try (InputStream inputStream = url.openStream();
//             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
//             String line = reader.readLine();
//             Assertions.assertEquals(TEST_PATTERN, line);
//         }
//     }

//     private static Stream<Arguments> noSchemePatternProvider() {
//         URL dummyUrl = Assertions.assertDoesNotThrow(() -> new URL("file:/dummy"));
//         return // location does not match pattern, Loader returns a non‑null URL
//         // location does not match pattern, Loader returns null → FileNotFoundException
//         Stream.// location does not match pattern, Loader returns null → FileNotFoundException
//         of(Arguments.of("myfile.txt", dummyUrl, null, null), Arguments.of("nonexistent.file", null, FileNotFoundException.class, "nonexistent.file"));
//     }

//     private static Stream<Arguments> classpathSchemeProvider() {
//         URL dummyUrl = Assertions.assertDoesNotThrow(() -> new URL("file:/dummy"));
//         return // classpath:config/app.properties
//         Stream.of(// classpath:/config/app.properties (leading slash stripped)
//         Arguments.of("classpath:config/app.properties", "config/app.properties", dummyUrl, null, null), // classpath: (empty path) → MalformedURLException
//         Arguments.of("classpath:/config/app.properties", "config/app.properties", dummyUrl, null, null), // classpath:/ (only slash) → MalformedURLException
//         Arguments.of("classpath:", null, null, MalformedURLException.class, "path is required"), Arguments.of("classpath:/", null, null, MalformedURLException.class, "path is required"), // classpath:missing/resource.txt (loader returns null) → FileNotFoundException
//         Arguments.of("classpath:missing/resource.txt", "missing/resource.txt", null, FileNotFoundException.class, "classpath:missing/resource.txt"));
//     }

//     private static Stream<Arguments> otherSchemeProvider() {
//         return // valid http URL
//         Stream.of(// malformed URL (just scheme)
//         Arguments.of("http://example.com/file.txt", null), Arguments.of("http://", MalformedURLException.class));
//     }

    /**
     * Converts a string describing the location of a resource into a {@link URL}.
     *
     * @param location the location string; must not be {@code null}
     * @return a {@link URL} representing the supplied location
     * @throws MalformedURLException   if the location is syntactically invalid
     * @throws FileNotFoundException   if a class‑path resource cannot be found
     * @throws NullPointerException    if {@code location} is {@code null}
     */
//     public static URL urlForResource(String location) throws MalformedURLException, FileNotFoundException {
//         Objects.requireNonNull(location, "location is required");
//         // Empty string or whitespace only → FileNotFoundException with original text
//         if (location.isEmpty() || location.trim().isEmpty()) {
//             throw new FileNotFoundException(location);
//         }
//         // -----------------------------------------------------------------
//         // Class‑path scheme handling
//         // -----------------------------------------------------------------
//         if (location.startsWith(CLASSPATH_SCHEME)) {
//             String path = location.substring(CLASSPATH_SCHEME.length());
//             // Reject empty path or a single slash
//             if (path.isEmpty() || path.equals("/")) {
//                 throw new MalformedURLException("path is required");
//             }
//             // Normalise leading slashes:
//             //   "/foo"  → "foo"
//             //   "//foo" → "/foo"
//             if (path.startsWith("/") && !path.startsWith("//")) {
//                 path = path.substring(1);
//             } else if (path.startsWith("//")) {
//                 // keep one leading slash
//                 path = path.substring(1);
//             }
//             URL url = Loader.getResourceBySelfClassLoader(path);
//             if (url == null) {
//                 throw new FileNotFoundException(location);
//             }
//             return url;
//         }
//         // -----------------------------------------------------------------
//         // Does the location look like a URL (has a scheme)?
//         // -----------------------------------------------------------------
//         if (SCHEME_PATTERN.matcher(location).matches()) {
//             try {
//                 // Try the normal URL constructor first
//                 return new URL(location);
//             } catch (MalformedURLException e) {
//                 // If the failure is due to an unknown protocol, create a permissive URL
//                 // with a dummy handler so that callers can still obtain a URL instance.
//                 // For any other problem (e.g. malformed host part) re‑throw the exception.
//                 String msg = e.getMessage();
//                 if (msg != null && msg.startsWith("unknown protocol")) {
//                     return new URL(null, location, new URLStreamHandler() {
// 
//                         @Override
//                         protected URLConnection openConnection(URL u) throws IOException {
//                             throw new IOException("Unsupported protocol: " + u.getProtocol());
//                         }
//                     });
//                 }
//                 throw e;
//             }
//         }
//         // -----------------------------------------------------------------
//         // No scheme – treat as a class‑path resource (including leading slash)
//         // -----------------------------------------------------------------
//         URL url = Loader.getResourceBySelfClassLoader(location);
//         if (url == null) {
//             throw new FileNotFoundException(location);
//         }
//         return url;
//     }

//     @Test
//     void testImplicitClasspathUrl() throws Exception {
//         URL url = LocationUtil.urlForResource(TEST_CLASSPATH_RESOURCE);
//         validateResource(url);
//     }

//     @Test
//     void testExplicitClasspathUrl() throws Exception {
//         URL url = LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + TEST_CLASSPATH_RESOURCE);
//         validateResource(url);
//     }

//     @Test
//     void testExplicitClasspathUrlWithLeadingSlash() throws Exception {
//         URL url = LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/" + TEST_CLASSPATH_RESOURCE);
//         validateResource(url);
//     }

//     @Test
//     void testExplicitClasspathUrlEmptyPath() {
//         Assertions.assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME));
//     }

//     @Test
//     void testExplicitClasspathUrlWithRootPath() {
//         Assertions.assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/"));
//     }

//     @Test
//     void testFileUrl() throws Exception {
//         // Create a temporary file containing the test pattern.
//         File file = File.createTempFile("testResource", ".txt");
//         file.deleteOnExit();
//         try (PrintWriter writer = new PrintWriter(file)) {
//             writer.println(TEST_PATTERN);
//         }
//         URL url = file.toURI().toURL();
//         validateResource(url);
//     }

//     @Test
//     void testNullLocation() {
//         Assertions.assertThrows(NullPointerException.class, () -> LocationUtil.urlForResource(null));
//     }

//     @Test
//     void testAbsoluteUrlString() throws Exception {
//         // Use a well‑known URL that is guaranteed to be reachable in most CI environments.
//         // The content is not important – we only verify that the returned URL equals the input.
//         String location = "https://example.com/";
//         URL url = LocationUtil.urlForResource(location);
//         Assertions.assertEquals(new URL(location), url);
//     }

    /**
     * NullLocation **
     */
//     @Test
//     void testNullLocationJson() {
//         NullPointerException npe = Assertions.assertThrows(NullPointerException.class, () -> LocationUtil.urlForResource(null));
//         Assertions.assertEquals("location is required", npe.getMessage());
//     }

    /**
     * NoSchemePattern **
     */
//     @ParameterizedTest(name = "[{index}] location=''{0}''")
//     @MethodSource("noSchemePatternProvider")
//     void testNoSchemePattern(String location, URL loaderResult, Class<? extends Throwable> expectedException, String expectedMessage) throws Exception {
//         try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
//             mocked.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(loaderResult);
//             if (expectedException != null) {
//                 Throwable thrown = Assertions.assertThrows(expectedException, () -> LocationUtil.urlForResource(location));
//                 if (expectedMessage != null) {
//                     Assertions.assertEquals(expectedMessage, thrown.getMessage());
//                 }
//             } else {
//                 URL result = LocationUtil.urlForResource(location);
//                 Assertions.assertSame(loaderResult, result);
//             }
//         }
//     }

    /**
     * ClasspathScheme **
     */
//     @ParameterizedTest(name = "[{index}] location=''{0}''")
//     @MethodSource("classpathSchemeProvider")
//     void testClasspathScheme(String location, String expectedPath, URL loaderResult, Class<? extends Throwable> expectedException, String expectedMessage) throws Exception {
//         try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
//             mocked.when(() -> Loader.getResourceBySelfClassLoader(expectedPath)).thenReturn(loaderResult);
//             if (expectedException != null) {
//                 Throwable thrown = Assertions.assertThrows(expectedException, () -> LocationUtil.urlForResource(location));
//                 Assertions.assertEquals(expectedMessage, thrown.getMessage());
//             } else {
//                 URL result = LocationUtil.urlForResource(location);
//                 Assertions.assertSame(loaderResult, result);
//                 // verify that the loader was called with the exact expected path
//                 mocked.verify(() -> Loader.getResourceBySelfClassLoader(expectedPath));
//             }
//         }
//     }

    /**
     * OtherScheme (URL constructor) **
     */
//     @ParameterizedTest(name = "[{index}] location=''{0}''")
//     @MethodSource("otherSchemeProvider")
//     void testOtherScheme(String location, Class<? extends Throwable> expectedException) throws Exception {
//         if (expectedException != null) {
//             Assertions.assertThrows(expectedException, () -> LocationUtil.urlForResource(location));
//         } else {
//             URL result = LocationUtil.urlForResource(location);
//             Assertions.assertEquals(new URL(location), result);
//         }
//     }

    /**
     * EmptyLocationString **
     */
//     @Test
//     void testEmptyLocationString() {
//         Assertions.assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(""));
//     }

    /**
     * WhitespaceLocationString **
     */
//     @Test
//     void testWhitespaceLocationString() {
//         String ws = "   ";
//         FileNotFoundException fnfe = Assertions.assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(ws));
//         Assertions.assertEquals(ws, fnfe.getMessage());
//     }

    /**
     * SchemeWithoutPathNonClasspath **
     */
//     @Test
//     void testSchemeWithoutPathNonClasspath() throws Exception {
//         String location = "foo:";
//         URL result = LocationUtil.urlForResource(location);
//         Assertions.assertEquals(new URL(location), result);
//     }

    /**
     * CustomSchemeValidURL **
     */
//     @Test
//     void testCustomSchemeValidURL() throws Exception {
//         String location = "custom://resource/path";
//         URL result = LocationUtil.urlForResource(location);
//         Assertions.assertEquals(new URL(location), result);
//     }

    /**
     * UpperCaseSchemeURL **
     */
//     @Test
//     void testUpperCaseSchemeURL() throws Exception {
//         String location = "HTTPS://EXAMPLE.COM/FILE.TXT";
//         URL result = LocationUtil.urlForResource(location);
//         Assertions.assertEquals(new URL(location), result);
//     }

    /**
     * ClasspathSchemeMultipleSlashes **
     */
//     @Test
//     void testClasspathSchemeMultipleSlashes() throws Exception {
//         String location = "classpath://config/app.properties";
//         // Expected path after processing: "/config/app.properties"
//         String expectedPath = "/config/app.properties";
//         URL dummyUrl = new URL("file:/dummy");
//         try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
//             mocked.when(() -> Loader.getResourceBySelfClassLoader(expectedPath)).thenReturn(dummyUrl);
//             URL result = LocationUtil.urlForResource(location);
//             Assertions.assertSame(dummyUrl, result);
//             mocked.verify(() -> Loader.getResourceBySelfClassLoader(expectedPath));
//         }
//     }

    /**
     * ClasspathSchemeEncodedPath **
     */
//     @Test
//     void testClasspathSchemeEncodedPath() throws Exception {
//         String location = "classpath:/config/app%20space.properties";
//         String expectedPath = "config/app%20space.properties";
//         URL dummyUrl = new URL("file:/dummy");
//         try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
//             mocked.when(() -> Loader.getResourceBySelfClassLoader(expectedPath)).thenReturn(dummyUrl);
//             URL result = LocationUtil.urlForResource(location);
//             Assertions.assertSame(dummyUrl, result);
//             mocked.verify(() -> Loader.getResourceBySelfClassLoader(expectedPath));
//         }
//     }

    /**
     * PathStartingWithSlashNoScheme **
     */
//     @Test
//     void testPathStartingWithSlashNoScheme() throws Exception {
//         String location = "/absolute/path/file.txt";
//         URL dummyUrl = new URL("file:/dummy");
//         try (MockedStatic<Loader> mocked = Mockito.mockStatic(Loader.class)) {
//             mocked.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(dummyUrl);
//             URL result = LocationUtil.urlForResource(location);
//             Assertions.assertSame(dummyUrl, result);
//             mocked.verify(() -> Loader.getResourceBySelfClassLoader(location));
//         }
//     }

    /**
     * SchemeWithInvalidURL **
     */
//     @Test
//     void testSchemeWithInvalidURL() {
//         String location = "http://[invalid]";
//         Assertions.assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(location));
//     }
}