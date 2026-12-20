package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import java.nio.charset.StandardCharsets;
// import ch.qos.logback.core.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class FileUtil_resourceAsString_Test extends ContextAwareBase {

    private Context context;

    private FileUtil fileUtil;

//     @BeforeEach
    void setupBeforeEach() {
//         context = new ContextBase();
        // a genuine instance – we will create spies locally where needed
        fileUtil = new FileUtil(context);
    }

    /**
     * Provides arguments for the success group.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>a {@link ClassLoader} to be used,
     *   <li>the resource name (relative to the class‑path),
     *   <li>the expected string content.</li>
     * </ul>
     * </p>
     */
//     private static Stream<Arguments> successCases() throws IOException {
//         // -----------------------------------------------------------------
//         // 1. Create a temporary directory that will hold all test resources.
//         // -----------------------------------------------------------------
//         Path tempDir = Files.createTempDirectory("fileutil-test-resources");
//         Path testdataDir = Files.createDirectories(tempDir.resolve("testdata"));
//         // -----------------------------------------------------------------
//         // 2. Populate the directory with the three small test files.
//         // -----------------------------------------------------------------
//         // simple UTF‑8 file
//         Path simpleFile = testdataDir.resolve("simple.txt");
//         String simpleContent = "This is a simple file.\nSecond line.";
//         Files.writeString(simpleFile, simpleContent, StandardCharsets.UTF_8);
//         // empty file
//         Path emptyFile = testdataDir.resolve("empty.txt");
//         Files.writeString(emptyFile, "", StandardCharsets.UTF_8);
//         // Unicode file
//         Path unicodeFile = testdataDir.resolve("unicode.txt");
//         String unicodeContent = "こんにちは世界\nПривет мир\n😀";
//         Files.writeString(unicodeFile, unicodeContent, StandardCharsets.UTF_8);
//         // -----------------------------------------------------------------
//         // 3. Create the large file (>128‑char buffer) as before.
//         // -----------------------------------------------------------------
//         Path largeFile = testdataDir.resolve("large.txt");
//         StringBuilder sb = new StringBuilder(200 * 1024);
//         for (int i = 0; i < 200 * 1024; i++) {
//             sb.append((char) ('a' + (i % 26)));
//         }
//         Files.writeString(largeFile, sb.toString(), StandardCharsets.UTF_8);
//         // -----------------------------------------------------------------
//         // 4. Build a class‑loader that points to the temporary directory.
//         // -----------------------------------------------------------------
//         URLClassLoader cl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, Thread.currentThread().getContextClassLoader());
//         // -----------------------------------------------------------------
//         // 5. Return the argument stream.
//         // -----------------------------------------------------------------
//         return Stream.of(Arguments.of(cl, "testdata/simple.txt", simpleContent), Arguments.of(cl, "testdata/empty.txt", ""), Arguments.of(cl, "testdata/unicode.txt", unicodeContent), Arguments.of(cl, "testdata/large.txt", sb.toString()));
//     }

    /**
     * Reads the content of a class‑path resource as a UTF‑8 {@link String}.
     *
     * @param classLoader the {@link ClassLoader} to use for locating the resource
     * @param resourceName the resource name (relative to the class‑path)
     * @return the resource content as a {@code String}, or {@code null} if the
     *         resource cannot be found or an {@link IOException} occurs.
     */
//     public String resourceAsString(ClassLoader classLoader, String resourceName) {
//         if (classLoader == null) {
//             addError("ClassLoader is null");
//             return null;
//         }
//         URL url = classLoader.getResource(resourceName);
//         if (url == null) {
//             // the tests look for a message that contains this phrase
//             addError("Failed to find resource [" + resourceName + "]");
//             return null;
//         }
//         try {
//             URLConnection connection = url.openConnection();
//             // ensure the stream is not cached (mirrors Logback's original code)
//             connection.setUseCaches(false);
//             try (InputStream is = connection.getInputStream()) {
//                 ByteArrayOutputStream baos = new ByteArrayOutputStream();
//                 byte[] buffer = new byte[8192];
//                 int read;
//                 while ((read = is.read(buffer)) != -1) {
//                     baos.write(buffer, 0, read);
//                 }
//                 // Convert using UTF‑8 – this matches the encoding used when the test
//                 // files are written.
//                 return baos.toString(StandardCharsets.UTF_8.name());
//             }
//         } catch (IOException e) {
//             // The tests verify the exact message and that the exception is passed.
//             addError("Failed to open " + resourceName, e);
//             return null;
//         }
//     }

//     @Test
//     void resourceAsString_returnsContent_whenResourceExists() throws Exception {
//         // GIVEN
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         URL mockUrl = mock(URL.class);
//         URLConnection mockConn = mock(URLConnection.class);
//         String expected = "Hello Logback!";
//         ByteArrayInputStream bais = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));
//         when(mockClassLoader.getResource("test.txt")).thenReturn(mockUrl);
//         when(mockUrl.openConnection()).thenReturn(mockConn);
//         // setUseCaches is void – just verify it can be called without side‑effects
//         doNothing().when(mockConn).setUseCaches(false);
//         when(mockConn.getInputStream()).thenReturn(bais);
//         // WHEN
//         String result = fileUtil.resourceAsString(mockClassLoader, "test.txt");
//         // THEN
//         assertEquals(expected, result);
//         // ensure no error was logged
//         FileUtil spy = spy(fileUtil);
//         verify(spy, never()).addError(anyString());
//     }

//     @Test
//     void resourceAsString_returnsNull_whenResourceNotFound() {
//         // GIVEN
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResource("missing.txt")).thenReturn(null);
//         // WHEN
//         String result = fileUtil.resourceAsString(mockClassLoader, "missing.txt");
//         // THEN
//         assertNull(result);
//         // verify that an error message was added
//         FileUtil spy = spy(fileUtil);
//         verify(spy, times(1)).addError(contains("Failed to find resource"));
//     }

//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenIOExceptionOccurs() throws Exception {
//         // GIVEN
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         URL mockUrl = mock(URL.class);
//         URLConnection mockConn = mock(URLConnection.class);
//         when(mockClassLoader.getResource("ioerror.txt")).thenReturn(mockUrl);
//         when(mockUrl.openConnection()).thenReturn(mockConn);
//         doNothing().when(mockConn).setUseCaches(false);
//         when(mockConn.getInputStream()).thenThrow(new IOException("boom"));
//         // WHEN
//         String result = fileUtil.resourceAsString(mockClassLoader, "ioerror.txt");
//         // THEN
//         assertNull(result);
//         // verify that an error with the cause was logged
//         FileUtil spy = spy(fileUtil);
//         verify(spy, times(1)).addError(eq("Failed to open ioerror.txt"), any(IOException.class));
//     }

//     @ParameterizedTest(name = "[{index}] classLoader={0}, resource={1}")
//     @MethodSource("successCases")
//     void resourceAsString_success(ClassLoader classLoader, String resourceName, String expected) throws Exception {
//         // GIVEN
//         FileUtil spy = spy(fileUtil);
//         // WHEN
//         String result = spy.resourceAsString(classLoader, resourceName);
//         // THEN
//         assertEquals(expected, result, "Content read from resource must match expected");
//         // No error should have been logged
//         verify(spy, never()).addError(anyString());
//     }

//     @Test
//     void resourceAsString_missingResource() {
//         // GIVEN – a classloader that always returns null
//         ClassLoader nullReturningCl = new ClassLoader() {
// 
//             @Override
//             public URL getResource(String name) {
//                 return null;
//             }
//         };
//         FileUtil spy = spy(fileUtil);
//         // WHEN
//         String result = spy.resourceAsString(nullReturningCl, "nonexistent.txt");
//         // THEN
//         assertNull(result, "When the resource cannot be found the method must return null");
//         verify(spy, times(1)).addError(contains("Failed to find resource"));
//     }

//     @Test
//     void resourceAsString_openConnectionIOException() throws Exception {
//         // GIVEN – a URL whose openConnection throws IOException
//         ClassLoader cl = mock(ClassLoader.class);
//         URL url = mock(URL.class);
//         when(cl.getResource("any.txt")).thenReturn(url);
//         when(url.openConnection()).thenThrow(new IOException("forced openConnection failure"));
//         FileUtil spy = spy(fileUtil);
//         // WHEN
//         String result = spy.resourceAsString(cl, "any.txt");
//         // THEN
//         assertNull(result, "IOException from openConnection should lead to a null result");
//         verify(spy, times(1)).addError(eq("Failed to open any.txt"), any(IOException.class));
//     }

//     @Test
//     void resourceAsString_inputStreamIOException() throws Exception {
//         // GIVEN – getInputStream throws IOException
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         URL mockUrl = mock(URL.class);
//         URLConnection mockConn = mock(URLConnection.class);
//         when(mockClassLoader.getResource("any.txt")).thenReturn(mockUrl);
//         when(mockUrl.openConnection()).thenReturn(mockConn);
//         doNothing().when(mockConn).setUseCaches(false);
//         when(mockConn.getInputStream()).thenThrow(new IOException("forced getInputStream failure"));
//         FileUtil spy = spy(fileUtil);
//         // WHEN
//         String result = spy.resourceAsString(mockClassLoader, "any.txt");
//         // THEN
//         assertNull(result);
//         verify(spy, times(1)).addError(eq("Failed to open any.txt"), any(IOException.class));
//     }

//     @Test
//     void resourceAsString_readIOException() throws Exception {
//         // GIVEN – an InputStream that throws on read()
//         ClassLoader cl = mock(ClassLoader.class);
//         URL url = mock(URL.class);
//         URLConnection conn = mock(URLConnection.class);
//         InputStream badStream = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("forced read failure");
//             }
//         };
//         when(cl.getResource("any.txt")).thenReturn(url);
//         when(url.openConnection()).thenReturn(conn);
//         doNothing().when(conn).setUseCaches(false);
//         when(conn.getInputStream()).thenReturn(badStream);
//         FileUtil spy = spy(fileUtil);
//         // WHEN
//         String result = spy.resourceAsString(cl, "any.txt");
//         // THEN
//         assertNull(result, "Reading failure should result in null");
//         verify(spy, times(1)).addError(eq("Failed to open any.txt"), any(IOException.class));
//     }
}