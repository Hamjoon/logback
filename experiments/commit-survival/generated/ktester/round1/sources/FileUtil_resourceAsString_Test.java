package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileUtil_resourceAsString_Test {

    private Context context;

    private FileUtil fileUtil;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        // a real instance – each test will turn it into a spy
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
    private static Stream<Arguments> successCases() throws IOException {
        // 1. simple UTF‑8 file
        String simpleName = "testdata/simple.txt";
        String simpleExpected = Files.readString(Paths.get("src/test/resources", simpleName), StandardCharsets.UTF_8);
        // 2. empty file
        String emptyName = "testdata/empty.txt";
        // empty file → empty string
        String emptyExpected = "";
        // 3. Unicode file
        String unicodeName = "testdata/unicode.txt";
        String unicodeExpected = Files.readString(Paths.get("src/test/resources", unicodeName), StandardCharsets.UTF_8);
        // 4. Large file (>128‑char buffer).  We create it on‑the‑fly.
        Path tempDir = Files.createTempDirectory("fileutil-test");
        Path largeDir = Files.createDirectories(tempDir.resolve("testdata"));
        Path largeFile = largeDir.resolve("large.txt");
        // ~200 KB of repeating pattern
        StringBuilder sb = new StringBuilder(200 * 1024);
        for (int i = 0; i < 200 * 1024; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        Files.writeString(largeFile, sb.toString(), StandardCharsets.UTF_8);
        // custom classloader that points to the temporary directory
        URLClassLoader largeClassLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, Thread.currentThread().getContextClassLoader());
        // Return the stream of arguments
        return Stream.of(Arguments.of(Thread.currentThread().getContextClassLoader(), simpleName, simpleExpected), Arguments.of(Thread.currentThread().getContextClassLoader(), emptyName, emptyExpected), Arguments.of(Thread.currentThread().getContextClassLoader(), unicodeName, unicodeExpected), Arguments.of(largeClassLoader, "testdata/large.txt", sb.toString()));
    }

    @Test
    void resourceAsString_returnsContent_whenResourceExists() throws Exception {
        // GIVEN
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        URL mockUrl = mock(URL.class);
        URLConnection mockConn = mock(URLConnection.class);
        String expected = "Hello Logback!";
        ByteArrayInputStream bais = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));
        when(mockClassLoader.getResource("test.txt")).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        // setUseCaches is void – just verify it can be called without side‑effects
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenReturn(bais);
        // WHEN
        String result = fileUtil.resourceAsString(mockClassLoader, "test.txt");
        // THEN
        assertEquals(expected, result);
        // ensure no error was logged
        verify(fileUtil, never()).addError(anyString());
    }

    @Test
    void resourceAsString_returnsNull_whenResourceNotFound() {
        // GIVEN
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        when(mockClassLoader.getResource("missing.txt")).thenReturn(null);
        // WHEN
        String result = fileUtil.resourceAsString(mockClassLoader, "missing.txt");
        // THEN
        assertNull(result);
        // verify that an error message was added
        verify(fileUtil, times(1)).addError(contains("Failed to find resource"));
    }

    @Test
    void resourceAsString_returnsNull_andLogsError_whenIOExceptionOccurs() throws Exception {
        // GIVEN
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        URL mockUrl = mock(URL.class);
        URLConnection mockConn = mock(URLConnection.class);
        when(mockClassLoader.getResource("ioerror.txt")).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenThrow(new IOException("boom"));
        // WHEN
        String result = fileUtil.resourceAsString(mockClassLoader, "ioerror.txt");
        // THEN
        assertNull(result);
        // verify that an error with the cause was logged
        verify(fileUtil, times(1)).addError(eq("Failed to open ioerror.txt"), any(IOException.class));
    }

    @ParameterizedTest(name = "[{index}] classLoader={0}, resource={1}")
    @MethodSource("successCases")
    void resourceAsString_success(ClassLoader classLoader, String resourceName, String expected) throws Exception {
        // GIVEN
        // spy to verify that no error is logged
        FileUtil spy = spy(fileUtil);
        // WHEN
        String result = spy.resourceAsString(classLoader, resourceName);
        // THEN
        assertEquals(expected, result, "Content read from resource must match expected");
        // No error should have been logged
        verify(spy, never()).addError(anyString());
    }

    @Test
    void resourceAsString_missingResource() {
        // GIVEN – a classloader that always returns null
        ClassLoader nullReturningCl = new ClassLoader() {

            @Override
            public URL getResource(String name) {
                return null;
            }
        };
        FileUtil spy = spy(fileUtil);
        // WHEN
        String result = spy.resourceAsString(nullReturningCl, "nonexistent.txt");
        // THEN
        assertNull(result, "When the resource cannot be found the method must return null");
        verify(spy, times(1)).addError(contains("Failed to find resource"));
    }

    @Test
    void resourceAsString_openConnectionIOException() throws Exception {
        // GIVEN – a URL whose openConnection throws IOException
        ClassLoader cl = mock(ClassLoader.class);
        URL url = mock(URL.class);
        when(cl.getResource("any.txt")).thenReturn(url);
        when(url.openConnection()).thenThrow(new IOException("forced openConnection failure"));
        FileUtil spy = spy(fileUtil);
        // WHEN
        String result = spy.resourceAsString(cl, "any.txt");
        // THEN
        assertNull(result, "IOException from openConnection should lead to a null result");
        verify(spy, times(1)).addError(eq("Failed to open any.txt"), any(IOException.class));
    }

    @Test
    void resourceAsString_inputStreamIOException() throws Exception {
        // GIVEN – getInputStream throws IOException
        ClassLoader mockClassLoader = mock(ClassLoader.class);
        URL mockUrl = mock(URL.class);
        URLConnection mockConn = mock(URLConnection.class);
        when(mockClassLoader.getResource("any.txt")).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenThrow(new IOException("forced getInputStream failure"));
        FileUtil spy = spy(fileUtil);
        // WHEN
        String result = spy.resourceAsString(mockClassLoader, "any.txt");
        // THEN
        assertNull(result);
        verify(spy, times(1)).addError(eq("Failed to open any.txt"), any(IOException.class));
    }

    @Test
    void resourceAsString_readIOException() throws Exception {
        // GIVEN – an InputStream that throws on read()
        ClassLoader cl = mock(ClassLoader.class);
        URL url = mock(URL.class);
        URLConnection conn = mock(URLConnection.class);
        InputStream badStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced read failure");
            }
        };
        when(cl.getResource("any.txt")).thenReturn(url);
        when(url.openConnection()).thenReturn(conn);
        doNothing().when(conn).setUseCaches(false);
        when(conn.getInputStream()).thenReturn(badStream);
        FileUtil spy = spy(fileUtil);
        // WHEN
        String result = spy.resourceAsString(cl, "any.txt");
        // THEN
        assertNull(result, "Reading failure should result in null");
        verify(spy, times(1)).addError(eq("Failed to open any.txt"), any(IOException.class));
    }
}
