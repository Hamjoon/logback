package ch.qos.logback.core.property;

import java.net.URL;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ch.qos.logback.core.util.Loader;

@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_getPropertyValue_Test {

    /**
     * Instance under test – spied so we can verify calls to {@code addError}.
     */
    private ResourceExistsPropertyDefiner definer;

    /**
     * Mock for the static {@link Loader} class.
     */
    private MockedStatic<Loader> loaderMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test.
        definer = spy(new ResourceExistsPropertyDefiner());
        // Initialise the static mock – it will be configured inside each test.
        loaderMock = Mockito.mockStatic(Loader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference between tests.
        if (loaderMock != null) {
            loaderMock.close();
        }
    }

    @Test
    void getPropertyValue_whenResourceNotSet_returnsNullAndAddsError() {
        // GIVEN – the "resource" property is left unset (null)
        // (no call to setResource)
        // WHEN
        String result = definer.getPropertyValue();
        // THEN
        assertNull(result, "Result should be null when resource is not configured");
        verify(definer, times(1)).addError("The \"resource\" property must be set.");
        // Loader must never be consulted because we bail out early.
        loaderMock.verifyNoInteractions();
    }

    @Test
    void getPropertyValue_whenResourceIsEmptyString_returnsNullAndAddsError() {
        // GIVEN – an empty string is supplied as the resource
        definer.setResource("");
        // WHEN
        String result = definer.getPropertyValue();
        // THEN
        assertNull(result, "Result should be null when resource is empty");
        verify(definer, times(1)).addError("The \"resource\" property must be set.");
        loaderMock.verifyNoInteractions();
    }

    @Test
    void getPropertyValue_whenResourceExists_returnsTrue() throws Exception {
        // GIVEN
        String resourceName = "some/existing/resource.txt";
        definer.setResource(resourceName);
        // Mock Loader to return a non‑null URL, simulating a found resource.
        URL fakeUrl = new URL("file:/tmp/fake-resource");
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenReturn(fakeUrl);
        // WHEN
        String result = definer.getPropertyValue();
        // THEN
        assertEquals("true", result, "Result should be \"true\" when the resource is found");
        // No error should be added.
        verify(definer, never()).addError(anyString());
    }

    @Test
    void getPropertyValue_whenResourceDoesNotExist_returnsFalse() {
        // GIVEN
        String resourceName = "non/existent/resource.txt";
        definer.setResource(resourceName);
        // Mock Loader to return null, indicating the resource is absent.
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenReturn(null);
        // WHEN
        String result = definer.getPropertyValue();
        // THEN
        assertEquals("false", result, "Result should be \"false\" when the resource is not found");
        // No error should be added.
        verify(definer, never()).addError(anyString());
    }

    @ParameterizedTest
    @ValueSource(strings = { "   ", "\t", "\n" })
    void getPropertyValue_whenResourceIsBlank_returnsNullAndAddsError(String blank) {
        // GIVEN – a whitespace‑only string (OptionHelper treats it as empty)
        definer.setResource(blank);
        // WHEN
        String result = definer.getPropertyValue();
        // THEN
        assertNull(result, "Result should be null when resource is blank");
        verify(definer, times(1)).addError("The \"resource\" property must be set.");
        loaderMock.verifyNoInteractions();
    }

    @Test
    void getPropertyValue_whenLoaderThrowsSecurityException_propagates() {
        // GIVEN
        String resourceName = "secure/resource.txt";
        definer.setResource(resourceName);
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> definer.getPropertyValue(), "SecurityException should propagate out of getPropertyValue()");
        assertEquals("access denied", ex.getMessage());
        verify(definer, never()).addError(anyString());
    }

    @Test
    void getPropertyValue_whenLoaderThrowsIllegalArgumentException_propagates() {
        // GIVEN
        String resourceName = "invalid::resource";
        definer.setResource(resourceName);
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenThrow(new IllegalArgumentException("malformed resource name"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> definer.getPropertyValue(), "IllegalArgumentException should propagate out of getPropertyValue()");
        assertEquals("malformed resource name", ex.getMessage());
        verify(definer, never()).addError(anyString());
    }

    @Test
    void getPropertyValue_whenLoaderThrowsRuntimeException_propagates() {
        // GIVEN
        String resourceName = "runtime/exception/resource";
        definer.setResource(resourceName);
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenThrow(new RuntimeException("unexpected error"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> definer.getPropertyValue(), "RuntimeException should propagate unchanged");
        assertEquals("unexpected error", ex.getMessage());
        verify(definer, never()).addError(anyString());
    }
}