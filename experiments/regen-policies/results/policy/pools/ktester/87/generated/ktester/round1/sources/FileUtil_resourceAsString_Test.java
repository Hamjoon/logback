package ch.qos.logback.core.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import ch.qos.logback.core.Context;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.clearInvocations;

/**
 * Unit tests for {@link FileUtil#resourceAsString(ClassLoader, String)}.
 */
@ExtendWith(MockitoExtension.class)
class FileUtil_resourceAsString_Test {

    @Mock
    Context mockContext;

    private FileUtil fileUtil;

    /**
     * Files that need to be removed after each test.
     */
    private final List<File> tempFiles = new ArrayList<>();

    /* --------------------------------------------------------------------- */
    private static class FailingURLStreamHandler extends URLStreamHandler {

        @Override
        protected URLConnection openConnection(URL u) {
            return new URLConnection(u) {

                @Override
                public void connect() {
                    // no real connection needed
                }

                @Override
                public InputStream getInputStream() throws IOException {
                    throw new IOException("forced failure for testing");
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise the class under test with a mocked Context
        fileUtil = new FileUtil(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // delete any temporary files created during a test
        for (File f : tempFiles) {
            try {
                Files.deleteIfExists(f.toPath());
            } catch (IOException ignored) {
                // ignore cleanup errors
            }
        }
        tempFiles.clear();
        // reset mock interactions
        clearInvocations(mockContext);
    }

    /**
     * Happy‑path test: the resource exists and its contents are returned as a String.
     */
//     @Test
//     void resourceAsString_returnsContent_whenResourceExists() throws Exception {
//         // ----- given -----
//         String expected = "Hello World!\nSecond line.";
//         // create a temporary file that will act as the resource
//         Path tempPath = Files.createTempFile("resource", ".txt");
//         Files.writeString(tempPath, expected, StandardOpenOption.WRITE);
//         File tempFile = tempPath.toFile();
//         // schedule for deletion
//         tempFiles.add(tempFile);
//         URL resourceUrl = tempFile.toURI().toURL();
// 
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResource("myResource.txt")).thenReturn(resourceUrl);
// 
//         // ----- when -----
//         String actual = fileUtil.resourceAsString(mockClassLoader, "myResource.txt");
// 
//         // ----- then -----
//         assertEquals(expected, actual);
//         verify(mockContext, never()).addError(anyString());
//     }

    /**
     * When the class loader cannot find the resource, the method returns {@code null}
     * and logs an error via {@code addError}.
     */
//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenResourceNotFound() {
//         // ----- given -----
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResource("missing.txt")).thenReturn(null);
// 
//         // ----- when -----
//         String result = fileUtil.resourceAsString(mockClassLoader, "missing.txt");
// 
//         // ----- then -----
//         assertNull(result);
//         verify(mockContext, times(1)).addError(contains("Failed to find resource [missing.txt]"));
//     }

    /**
     * Simulates an {@link IOException} while opening the URL connection.
     * The method should return {@code null} and log the failure.
     */
//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenIOExceptionOccurs() throws Exception {
//         // ----- given -----
//         URL failingUrl = new URL(null, "file:/does/not/matter", new FailingURLStreamHandler());
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResource("bad.txt")).thenReturn(failingUrl);
// 
//         // ----- when -----
//         String result = fileUtil.resourceAsString(mockClassLoader, "bad.txt");
// 
//         // ----- then -----
//         assertNull(result);
//         verify(mockContext, times(1)).addError(startsWith("Failed to open bad.txt"), any(IOException.class));
//     }

    /**
     * Passing a {@code null} ClassLoader should cause a {@link NullPointerException}
     * when the method tries to invoke {@code classLoader.getResource(...)}.
     */
//     @Test
//     void resourceAsString_throwsNullPointerException_whenClassLoaderIsNull() {
//         // ----- given -----
//         ClassLoader nullClassLoader = null;
// 
//         // ----- when / then -----
//         assertThrows(NullPointerException.class,
//                 () -> fileUtil.resourceAsString(nullClassLoader, "any.txt"));
//         // No error should be logged because the NPE occurs before any logging call.
//         verify(mockContext, never()).addError(anyString());
//     }

    /**
     * Passing a {@code null} resource name should cause a {@link NullPointerException}
     * from {@code ClassLoader#getResource(null)}.
     */
//     @Test
//     void resourceAsString_throwsNullPointerException_whenResourceNameIsNull() {
//         // ----- given -----
//         ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
// 
//         // ----- when / then -----
//         assertThrows(NullPointerException.class,
//                 () -> fileUtil.resourceAsString(classLoader, null));
//         verify(mockContext, never()).addError(anyString());
//     }

    /**
     * When a custom ClassLoader returns {@code null} for the URL,
     * the method must log an error and return {@code null}.
     */
//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenClassLoaderReturnsNullUrl() {
//         // ----- given -----
//         ClassLoader cl = new ClassLoader() {
//             @Override
//             public URL getResource(String name) {
//                 // simulate missing resource
//                 return null;
//             }
//         };
// 
//         // ----- when -----
//         String result = fileUtil.resourceAsString(cl, "missing.txt");
// 
//         // ----- then -----
//         assertNull(result);
//         verify(mockContext, times(1)).addError(contains("Failed to find resource [missing.txt]"));
//     }

    /**
     * Simulate a {@link IOException} thrown from {@code URLConnection#openConnection()}.
     * The method should catch the exception, log an error and return {@code null}.
     */
//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenOpenConnectionThrowsIOException() throws Exception {
//         // ----- given -----
//         URL url = new URL(null, "mock://openConnectionFail", new URLStreamHandler() {
//             @Override
//             protected URLConnection openConnection(URL u) throws IOException {
//                 throw new IOException("simulated openConnection failure");
//             }
//         });
//         ClassLoader cl = new ClassLoader() {
//             @Override
//             public URL getResource(String name) {
//                 return url;
//             }
//         };
// 
//         // ----- when -----
//         String result = fileUtil.resourceAsString(cl, "any.txt");
// 
//         // ----- then -----
//         assertNull(result);
//         verify(mockContext, times(1)).addError(startsWith("Failed to open any.txt"), any(IOException.class));
//     }

    /**
     * Simulate a {@link IOException} thrown from {@code URLConnection#getInputStream()}.
     * The method should catch the exception, log an error and return {@code null}.
     */
//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenGetInputStreamThrowsIOException() throws Exception {
//         // ----- given -----
//         URL url = new URL(null, "mock://getInputStreamFail", new URLStreamHandler() {
//             @Override
//             protected URLConnection openConnection(URL u) {
//                 return new URLConnection(u) {
//                     @Override
//                     public void connect() {
//                         // no real connection needed
//                     }
// 
//                     @Override
//                     public InputStream getInputStream() throws IOException {
//                         throw new IOException("simulated getInputStream failure");
//                     }
//                 };
//             }
//         });
//         ClassLoader cl = new ClassLoader() {
//             @Override
//             public URL getResource(String name) {
//                 return url;
//             }
//         };
// 
//         // ----- when -----
//         String result = fileUtil.resourceAsString(cl, "any.txt");
// 
//         // ----- then -----
//         assertNull(result);
//         verify(mockContext, times(1)).addError(startsWith("Failed to open any.txt"), any(IOException.class));
//     }

    /**
     * Simulate a {@link IOException} thrown while reading from the {@link InputStreamReader}.
     * The underlying {@code InputStream} throws on {@code read()}, causing the reader
     * to propagate the exception. The method should log the error and return {@code null}.
     */
//     @Test
//     void resourceAsString_returnsNull_andLogsError_whenReaderReadThrowsIOException() throws Exception {
//         // ----- given -----
//         URL url = new URL(null, "mock://readFail", new URLStreamHandler() {
//             @Override
//             protected URLConnection openConnection(URL u) {
//                 return new URLConnection(u) {
//                     @Override
//                     public void connect() {
//                         // nothing to do
//                     }
// 
//                     @Override
//                     public InputStream getInputStream() {
//                         // InputStream that throws on any read operation
//                         return new InputStream() {
//                             @Override
//                             public int read() throws IOException {
//                                 throw new IOException("simulated read failure");
//                             }
//                         };
//                     }
//                 };
//             }
//         });
//         ClassLoader cl = new ClassLoader() {
//             @Override
//             public URL getResource(String name) {
//                 return url;
//             }
//         };
// 
//         // ----- when -----
//         String result = fileUtil.resourceAsString(cl, "any.txt");
// 
//         // ----- then -----
//         assertNull(result);
//         verify(mockContext, times(1)).addError(startsWith("Failed to open any.txt"), any(IOException.class));
//     }
}