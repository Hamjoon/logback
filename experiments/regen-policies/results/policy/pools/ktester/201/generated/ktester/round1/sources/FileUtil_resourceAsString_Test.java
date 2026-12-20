package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.net.URL;
import java.net.URLConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.util.stream.IntStream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileUtil_resourceAsString_Test {

    private Context context;

    private FileUtil fileUtil;

    @BeforeEach
    void setupBeforeEach() {
        // FileUtil extends ContextAwareBase, which needs a Context in its constructor
        fileUtil = new FileUtil(new ContextBase());
    }

    /**
     * Verify that a valid resource is read completely and returned as a String.
     */
    @Test
    void resourceFoundAndReadSuccessfully(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "some/resource.txt";
        String expectedContent = "Hello Logback!\nSecond line.";
        // Mock the class‑loader hierarchy
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        // The method sets useCaches(false); we just verify that call
        doNothing().when(mockConn).setUseCaches(false);
        // Provide an InputStream that contains the expected content
        InputStream is = new ByteArrayInputStream(expectedContent.getBytes());
        when(mockConn.getInputStream()).thenReturn(is);
        // ----- when -----
        String result = fileUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertNotNull(result, "Result should not be null when resource exists");
        assertEquals(expectedContent, result, "The content read from the resource must match");
        // Verify interactions
        verify(mockClassLoader).getResource(resourceName);
        verify(mockUrl).openConnection();
        verify(mockConn).setUseCaches(false);
        verify(mockConn).getInputStream();
    }

    /**
     * When the resource cannot be located, the method should return {@code null}
     * and log an error via {@code addError}.
     */
    @Test
    void resourceNotFoundReturnsNull(@Mock ClassLoader mockClassLoader) {
        // ----- given -----
        String missingResource = "non/existent.txt";
        when(mockClassLoader.getResource(missingResource)).thenReturn(null);
        // Spy the FileUtil to capture the protected addError call
        FileUtil spyUtil = spy(new FileUtil(new ContextBase()));
        // ----- when -----
        String result = spyUtil.resourceAsString(mockClassLoader, missingResource);
        // ----- then -----
        assertNull(result, "Result must be null when the resource cannot be found");
        verify(mockClassLoader).getResource(missingResource);
        // Verify that addError was invoked with a message containing the resource name
        verify(spyUtil).addError(contains(missingResource));
    }

    /**
     * Simulate an {@link IOException} while opening the connection.
     * The method should return {@code null} and log the exception.
     */
    @Test
    void ioExceptionDuringOpenReturnsNull(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "bad/resource.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenThrow(new IOException("boom"));
        // Spy to capture addError with the exception
        FileUtil spyUtil = spy(new FileUtil(new ContextBase()));
        // ----- when -----
        String result = spyUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertNull(result, "Result must be null when an IOException occurs");
        verify(mockClassLoader).getResource(resourceName);
        verify(mockUrl).openConnection();
        verify(mockConn).setUseCaches(false);
        verify(mockConn).getInputStream();
        // Verify that addError was called with a message that includes the resource name
        // and that the thrown exception was passed as the cause.
        verify(spyUtil).addError(contains(resourceName), any(IOException.class));
    }

    /**
     * Simulate an {@link IOException} while reading from the InputStream.
     * The method should return {@code null} and log the exception.
     */
    @Test
    void ioExceptionDuringReadReturnsNull(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "badRead.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        // InputStream that throws IOException on the first read()
        InputStream failingStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("read failure");
            }
        };
        when(mockConn.getInputStream()).thenReturn(failingStream);
        FileUtil spyUtil = spy(new FileUtil(new ContextBase()));
        // ----- when -----
        String result = spyUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertNull(result, "Result must be null when an IOException occurs during read");
        verify(spyUtil).addError(contains(resourceName), any(IOException.class));
    }

    /**
     * If closing the InputStreamReader throws an {@link IOException},
     * the exception is ignored and the already‑read content is returned.
     */
    @Test
    void ioExceptionDuringCloseIsIgnored(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "closeFail.txt";
        String content = "partial";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        // InputStream that returns the content and whose close() throws IOException
        InputStream is = new ByteArrayInputStream(content.getBytes()) {

            @Override
            public void close() throws IOException {
                super.close();
                throw new IOException("close failure");
            }
        };
        when(mockConn.getInputStream()).thenReturn(is);
        // ----- when -----
        String result = fileUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertEquals(content, result, "Method should return content even if close() fails");
    }

    /**
     * Empty resource name – the class loader returns a URL that points to an empty file.
     * The method should return an empty string.
     */
    @Test
    void emptyResourceNameReturnsEmptyString(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        // ----- when -----
        String result = fileUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertNotNull(result, "Result should not be null for empty resource");
        assertEquals("", result, "Empty resource should yield empty string");
    }

    /**
     * Passing a {@code null} resource name causes {@link ClassLoader#getResource(null)}
     * to throw {@link NullPointerException}, which propagates out of the method.
     */
    @Test
    void nullResourceNameThrowsNPE(@Mock ClassLoader mockClassLoader) {
        // ----- given -----
        when(mockClassLoader.getResource(null)).thenThrow(new NullPointerException("null name"));
        // ----- when / then -----
        assertThrows(NullPointerException.class, () -> fileUtil.resourceAsString(mockClassLoader, null), "Null resource name should propagate NullPointerException");
    }

    /**
     * Large content (greater than the internal 128‑char buffer) must be read completely.
     */
    @Test
    void largeContentReadCompletely(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "large.txt";
        // generate 5 000 characters (e.g., 'a')
        String largeContent = IntStream.range(0, 5_000).mapToObj(i -> "a").reduce("", String::concat);
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(largeContent.getBytes()));
        // ----- when -----
        String result = fileUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertEquals(largeContent.length(), result.length(), "Length of result must match large content");
        assertEquals(largeContent, result, "Content must be read completely");
    }

    /**
     * Simulate {@link IOException} thrown by {@code URL#openConnection()}.
     * The method should return {@code null} and log the error.
     */
    @Test
    void ioExceptionOnOpenConnectionReturnsNull(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl) throws Exception {
        // ----- given -----
        String resourceName = "unreachable.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenThrow(new IOException("cannot open"));
        FileUtil spyUtil = spy(new FileUtil(new ContextBase()));
        // ----- when -----
        String result = spyUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertNull(result, "Result must be null when openConnection throws IOException");
        verify(spyUtil).addError(contains(resourceName), any(IOException.class));
    }

    /**
     * InputStream returns some bytes, then throws {@link IOException} on a subsequent read.
     * The method should return {@code null}.
     */
    @Test
    void partialReadThenIOExceptionReturnsNull(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "partial.txt";
        byte[] firstChunk = "first".getBytes();
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        InputStream partialFailStream = new InputStream() {

            private int readCount = 0;

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                if (readCount == 0) {
                    System.arraycopy(firstChunk, 0, b, off, firstChunk.length);
                    readCount++;
                    return firstChunk.length;
                }
                throw new IOException("forced failure after first chunk");
            }

            @Override
            public int read() throws IOException {
                // not used
                return -1;
            }
        };
        when(mockConn.getInputStream()).thenReturn(partialFailStream);
        FileUtil spyUtil = spy(new FileUtil(new ContextBase()));
        // ----- when -----
        String result = spyUtil.resourceAsString(mockClassLoader, resourceName);
        // ----- then -----
        assertNull(result, "Result must be null when a read later throws IOException");
        verify(spyUtil).addError(contains(resourceName), any(IOException.class));
    }

    /**
     * {@link URLConnection#getInputStream()} returns {@code null}.
     * This leads to a {@link NullPointerException} when the method tries to create an
     * {@link InputStreamReader}. The exception propagates.
     */
    @Test
    void nullInputStreamFromURLConnectionThrowsNPE(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl, @Mock URLConnection mockConn) throws Exception {
        // ----- given -----
        String resourceName = "nullstream.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenReturn(mockConn);
        doNothing().when(mockConn).setUseCaches(false);
        when(mockConn.getInputStream()).thenReturn(null);
        // ----- when / then -----
        assertThrows(NullPointerException.class, () -> fileUtil.resourceAsString(mockClassLoader, resourceName), "Null InputStream should cause NullPointerException");
    }

    /**
     * Passing a {@code null} {@link ClassLoader} leads to a {@link NullPointerException}
     * when invoking {@code classLoader.getResource(...)}.
     */
    @Test
    void nullClassLoaderThrowsNPE() {
        // ----- given -----
        ClassLoader nullLoader = null;
        String resourceName = "any.txt";
        // ----- when / then -----
        assertThrows(NullPointerException.class, () -> fileUtil.resourceAsString(nullLoader, resourceName), "Null ClassLoader should propagate NullPointerException");
    }

    /**
     * {@link SecurityException} thrown by {@code ClassLoader#getResource(...)} propagates.
     */
    @Test
    void securityExceptionOnGetResourcePropagates(@Mock ClassLoader mockClassLoader) {
        // ----- given -----
        String resourceName = "secure.txt";
        when(mockClassLoader.getResource(resourceName)).thenThrow(new SecurityException("blocked"));
        // ----- when / then -----
        assertThrows(SecurityException.class, () -> fileUtil.resourceAsString(mockClassLoader, resourceName), "SecurityException from getResource should propagate");
    }

    /**
     * {@link SecurityException} thrown by {@code URL#openConnection()} propagates.
     */
    @Test
    void securityExceptionOnOpenConnectionPropagates(@Mock ClassLoader mockClassLoader, @Mock URL mockUrl) throws Exception {
        // ----- given -----
        String resourceName = "secureOpen.txt";
        when(mockClassLoader.getResource(resourceName)).thenReturn(mockUrl);
        when(mockUrl.openConnection()).thenThrow(new SecurityException("open blocked"));
        // ----- when / then -----
        assertThrows(SecurityException.class, () -> fileUtil.resourceAsString(mockClassLoader, resourceName), "SecurityException from openConnection should propagate");
    }
}