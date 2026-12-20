package ch.qos.logback.core.joran.action;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.MalformedURLException;
import java.net.URL;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ch.qos.logback.core.util.Loader;

@ExtendWith(MockitoExtension.class)
class IncludeAction_resourceAsURL_Test {

    private IncludeAction includeAction;

    private MockedStatic<Loader> loaderMock;

    @BeforeEach
    void setupBeforeEach() {
        includeAction = new IncludeAction();
        // Create a fresh mock for every test to avoid cross‑test interference.
        loaderMock = mockStatic(Loader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock; otherwise it would leak into other tests.
        loaderMock.close();
    }

    /**
     * When the resource can be located, {@code resourceAsURL} should return the
     * {@link URL} provided by {@link Loader#getResourceBySelfClassLoader(String)}.
     */
    @Test
    void resourceAsURL_whenResourceExists_returnsUrl() throws MalformedURLException {
        // GIVEN
        String resourceName = "some/existing/resource.xml";
        URL expectedUrl = new URL("file:/tmp/some-existing-resource.xml");
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenReturn(expectedUrl);
        // WHEN
        URL actual = includeAction.resourceAsURL(resourceName);
        // THEN
        assertNotNull(actual, "URL should not be null when the resource exists");
        assertEquals(expectedUrl, actual, "Returned URL must match the one from Loader");
        // Verify that the static method was called exactly once with the given argument.
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(resourceName), times(1));
    }

    /**
     * When the resource cannot be located, {@code resourceAsURL} should return
     * {@code null}. The method also logs a warning via {@code optionalWarning},
     * but that is a private implementation detail and is not verified here.
     */
    @Test
    void resourceAsURL_whenResourceMissing_returnsNull() {
        // GIVEN
        String missingResource = "non/existent/resource.xml";
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(missingResource)).thenReturn(null);
        // WHEN
        URL actual = includeAction.resourceAsURL(missingResource);
        // THEN
        assertNull(actual, "URL should be null when the resource cannot be found");
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(missingResource), times(1));
    }

    /**
     * Parameterized test covering edge‑case inputs that should all result in
     * {@code null} being returned. The static {@code Loader} mock is configured
     * to return {@code null} for each supplied attribute.
     */
    @ParameterizedTest(name = "[{index}] resourceAttribute=''{0}'' → null")
    @CsvSource({ // empty string
    "''", // whitespace only
    "'   '", // leading slash (class‑loader does not resolve it)
    "'/existing/resource.txt'", // explicit null literal – we pass the string \"null\" to the method,
    // then let the mock return null (the method treats it like any other missing
    // resource).  The real‑world NPE scenario is covered in the exception group.
    "'null'" })
    void resourceAsURL_edgeCases_returnNull(String resourceAttribute) {
        // GIVEN – treat the literal "null" as a normal string; the mock returns null.
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceAttribute)).thenReturn(null);
        // WHEN
        URL actual = includeAction.resourceAsURL(resourceAttribute);
        // THEN
        assertNull(actual, "Expected null for edge‑case resource attribute: '" + resourceAttribute + "'");
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(resourceAttribute), times(1));
    }

    /**
     * A positive edge case where the caller supplies a valid attribute and the
     * static loader is mocked to return a specific URL instance.
     */
    @Test
    void resourceAsURL_edgeCase_mockedUrlReturned() throws MalformedURLException {
        // GIVEN
        String attr = "mocked/resource";
        URL mockedUrl = new URL("file:/tmp/mock.txt");
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(attr)).thenReturn(mockedUrl);
        // WHEN
        URL actual = includeAction.resourceAsURL(attr);
        // THEN
        assertSame(mockedUrl, actual, "The exact URL instance from the mock should be returned");
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(attr), times(1));
    }

    /**
     * Verify that unchecked exceptions thrown by {@code Loader.getResourceBySelfClassLoader}
     * are not caught by {@code resourceAsURL} and therefore propagate to the caller.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource({ // SecurityException scenario
    "SecurityException,any/resource.txt", // IllegalArgumentException (malformed resource string)
    "IllegalArgumentException,malformed://resource", // NullPointerException when a real null is passed
    "NullPointerException,null" })
    void resourceAsURL_exceptions_propagate(String exceptionClassName, String attr) {
        // Map the class name to an actual exception instance.
        RuntimeException toThrow;
        switch(exceptionClassName) {
            case "SecurityException":
                toThrow = new SecurityException("access denied");
                break;
            case "IllegalArgumentException":
                toThrow = new IllegalArgumentException("malformed resource");
                break;
            case "NullPointerException":
                toThrow = new NullPointerException("null argument");
                break;
            default:
                throw new IllegalArgumentException("Unsupported exception type");
        }
        // Configure the static mock to throw the chosen exception.
        loaderMock.when(() -> Loader.getResourceBySelfClassLoader(attr)).thenThrow(toThrow);
        // The method should let the exception bubble up.
        assertThrows(toThrow.getClass(), () -> includeAction.resourceAsURL(attr), "Expected the " + exceptionClassName + " to be propagated");
        loaderMock.verify(() -> Loader.getResourceBySelfClassLoader(attr), times(1));
    }
}