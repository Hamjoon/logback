package ch.qos.logback.core.property;

import java.net.URL;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.util.Loader;

@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_getPropertyValue_Test {

    private ResourceExistsPropertyDefiner definer;

    private MockedStatic<Loader> loaderMock;

    @BeforeEach
    void setupBeforeEach() {
        // Spy the instance so we can verify calls to the protected addError method.
        definer = spy(new ResourceExistsPropertyDefiner());
        // Mock the static Loader class.
        loaderMock = mockStatic(Loader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock.
        loaderMock.close();
    }

    @Test
    void whenResourceNotSet_thenErrorAddedAndNullReturned() {
        // No call to setResource – resourceStr stays null.
        String result = definer.getPropertyValue();
        assertNull(result, "Result should be null when resource is not set");
        verify(definer).addError("The \"resource\" property must be set.");
    }

    @Test
    void whenResourceIsEmptyOrBlank_thenErrorAddedAndNullReturned() {
        // blank string (all spaces)
        definer.setResource("   ");
        String result = definer.getPropertyValue();
        assertNull(result, "Result should be null when resource is blank");
        verify(definer).addError("The \"resource\" property must be set.");
    }

    @Test
    void whenResourceExists_thenTrueReturned() {
        String resource = "my/resource.txt";
        definer.setResource(resource);
        // Simulate that the resource is found on the classpath.
        URL dummyUrl = mock(URL.class);
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenReturn(dummyUrl);
        String result = definer.getPropertyValue();
        assertEquals("true", result, "Result should be \"true\" when resource is found");
        verify(definer, never()).addError(anyString());
    }

    @Test
    void whenResourceDoesNotExist_thenFalseReturned() {
        String resource = "missing/resource.txt";
        definer.setResource(resource);
        // Simulate that the resource cannot be located.
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenReturn(null);
        String result = definer.getPropertyValue();
        assertEquals("false", result, "Result should be \"false\" when resource is not found");
        verify(definer, never()).addError(anyString());
    }

    @Test
    void whenLoaderThrowsSecurityException_thenExceptionPropagates() {
        String resource = "secure/denied/resource.txt";
        definer.setResource(resource);
        // Configure the static mock to throw a SecurityException.
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenThrow(new SecurityException("Access denied"));
        // The SecurityException must bubble up – no handling inside the method.
        assertThrows(SecurityException.class, () -> definer.getPropertyValue(), "SecurityException should propagate to the caller");
    }

    @Test
    void whenLoaderThrowsIllegalArgumentException_thenExceptionPropagates() {
        String resource = "invalid::resource??";
        definer.setResource(resource);
        // Configure the static mock to throw an IllegalArgumentException.
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenThrow(new IllegalArgumentException("Malformed resource name"));
        // The IllegalArgumentException must bubble up – no handling inside the method.
        assertThrows(IllegalArgumentException.class, () -> definer.getPropertyValue(), "IllegalArgumentException should propagate to the caller");
    }
}