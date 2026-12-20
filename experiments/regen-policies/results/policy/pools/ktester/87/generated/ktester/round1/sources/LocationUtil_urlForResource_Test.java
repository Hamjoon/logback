package ch.qos.logback.core.util;

import static org.junit.jupiter.api.Assertions.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationUtil_urlForResource_Test {

    /**
     * Mocked static version of {@link Loader}.
     */
    private MockedStatic<Loader> loaderMock;

    /**
     * A temporary file that will be used as a dummy resource.
     */
    private Path tempFile;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that contains a known string.
        tempFile = Files.createTempFile("locationUtilTest", ".txt");
        Files.writeString(tempFile, "dummy content");
        // Initialise the static mock for Loader.
        loaderMock = mockStatic(Loader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock.
        if (loaderMock != null) {
            loaderMock.close();
        }
        // Delete the temporary file.
        try {
            Files.deleteIfExists(tempFile);
        } catch (IOException ignored) {
        }
    }

    /**
     * When the location does not match a scheme pattern, the method should delegate
     * to {@link Loader#getResourceBySelfClassLoader(String)}.
     */
    @Test
    void whenNoScheme_thenDelegatesToLoader() throws Exception {
        String location = "some/implicit/resource.txt";
        URL expectedUrl = tempFile.toUri().toURL();
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(expectedUrl);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals(expectedUrl, actual);
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(location), times(1));
    }

    /**
     * Explicit classpath scheme without leading slash should be stripped and then
     * delegated to the Loader.
     */
    @Test
    void whenExplicitClasspath_withoutLeadingSlash_thenDelegatesToLoader() throws Exception {
        String location = LocationUtil.CLASSPATH_SCHEME + "explicit/resource.txt";
        String stripped = "explicit/resource.txt";
        URL expectedUrl = tempFile.toUri().toURL();
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(stripped)).thenReturn(expectedUrl);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals(expectedUrl, actual);
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(stripped), times(1));
    }

    /**
     * Explicit classpath scheme with a leading slash should have the slash removed
     * before delegating to the Loader.
     */
    @Test
    void whenExplicitClasspath_withLeadingSlash_thenDelegatesToLoader() throws Exception {
        String location = LocationUtil.CLASSPATH_SCHEME + "/leading/slash/resource.txt";
        String stripped = "leading/slash/resource.txt";
        URL expectedUrl = tempFile.toUri().toURL();
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(stripped)).thenReturn(expectedUrl);
        URL actual = LocationUtil.urlForResource(location);
        assertEquals(expectedUrl, actual);
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(stripped), times(1));
    }

    /**
     * An explicit classpath scheme with an empty path should result in a
     * {@link MalformedURLException}.
     */
    @Test
    void whenExplicitClasspathEmptyPath_thenThrowsMalformedURLException() {
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME));
    }

    /**
     * An explicit classpath scheme with only a slash (i.e. root path) should also
     * result in a {@link MalformedURLException}.
     */
    @Test
    void whenExplicitClasspathRootPath_thenThrowsMalformedURLException() {
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/"));
    }

    /**
     * When the location matches a URL scheme (e.g. http), a {@link URL} should be
     * constructed directly.
     */
    @Test
    void whenLocationIsUrlScheme_thenCreatesUrlDirectly() throws Exception {
        String location = "http://example.com/";
        URL url = LocationUtil.urlForResource(location);
        assertEquals(new URL(location), url);
        // No interaction with Loader expected.
        loaderMock.verifyNoInteractions();
    }

    /**
     * If the Loader returns {@code null}, the method must throw a
     * {@link FileNotFoundException}.
     */
    @Test
    void whenLoaderReturnsNull_thenThrowsFileNotFoundException() {
        String location = "missing/resource.txt";
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(null);
        assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(location));
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(location), times(1));
    }

    /**
     * Passing a {@code null} location must result in a {@link NullPointerException}.
     */
    @Test
    void whenLocationIsNull_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocationUtil.urlForResource(null));
        // No interaction with Loader should happen.
        loaderMock.verifyNoInteractions();
    }

    /**
     * Verify that a {@code null} location throws a {@link NullPointerException}
     * with the exact message defined in the implementation.
     */
    @Test
    void whenLocationIsNull_thenThrowsNullPointerExceptionWithMessage() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> LocationUtil.urlForResource(null));
        assertEquals("location is required", ex.getMessage());
        loaderMock.verifyNoInteractions();
    }

    /**
     * Empty class‑path path (no characters after the scheme) must raise a
     * {@link MalformedURLException} with the message {@code "path is required"}.
     */
    @Test
    void whenExplicitClasspathEmptyPath_thenThrowsMalformedURLExceptionWithMessage() {
        MalformedURLException ex = assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME));
        assertEquals("path is required", ex.getMessage());
    }

    /**
     * Class‑path scheme followed by a single slash results in an empty path after
     * stripping the leading slash, therefore the same exception and message are
     * expected.
     */
    @Test
    void whenExplicitClasspathRootPath_thenThrowsMalformedURLExceptionWithMessage() {
        MalformedURLException ex = assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(LocationUtil.CLASSPATH_SCHEME + "/"));
        assertEquals("path is required", ex.getMessage());
    }

    /**
     * A location that matches the scheme pattern but is syntactically invalid
     * should cause the {@link URL} constructor to throw a {@link MalformedURLException}.
     */
    @Test
    void whenInvalidUrlScheme_thenThrowsMalformedURLException() {
        String badUrl = "ht!tp://bad_url";
        assertThrows(MalformedURLException.class, () -> LocationUtil.urlForResource(badUrl));
        // No interaction with Loader because the code goes straight to new URL(...)
        loaderMock.verifyNoInteractions();
    }

    /**
     * When a class‑path resource cannot be found, {@link Loader#getResourceBySelfClassLoader}
     * returns {@code null} and the method must throw {@link FileNotFoundException}.
     */
    @Test
    void whenClasspathResourceMissing_thenThrowsFileNotFoundException() {
        String location = LocationUtil.CLASSPATH_SCHEME + "nonexistent/resource.txt";
        String stripped = "nonexistent/resource.txt";
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(stripped)).thenReturn(null);
        assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(location));
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(stripped), times(1));
    }

    /**
     * When a non‑scheme location cannot be resolved via the class loader,
     * the method must also throw {@link FileNotFoundException}.
     */
    @Test
    void whenNonSchemeResourceMissing_thenThrowsFileNotFoundException() {
        String location = "missing_file.txt";
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(location)).thenReturn(null);
        assertThrows(FileNotFoundException.class, () -> LocationUtil.urlForResource(location));
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(location), times(1));
    }
}
