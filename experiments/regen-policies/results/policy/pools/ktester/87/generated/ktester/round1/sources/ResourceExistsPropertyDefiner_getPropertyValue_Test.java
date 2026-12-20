package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_getPropertyValue_Test {

    private ResourceExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Spy is required to verify the protected addError(...) call
        definer = spy(new ResourceExistsPropertyDefiner());
    }

    /**
     * Supplies the normal test cases described in the JSON specification.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// existing resource on classpath
        Arguments.of("existing-resource.txt", "true"), // resource not present on classpath
        Arguments.of("nonexistent-resource.txt", "false"), // null, empty and whitespace are treated as unset
        Arguments.of(null, null), Arguments.of("", null), Arguments.of("   ", null), // well‑known classpath resource that is guaranteed to exist
        Arguments.of("META-INF/MANIFEST.MF", "true"), // absolute path that does not exist on the classpath
        Arguments.of("/absolute/path/does/not/exist", "false"));
    }

    /**
     * Supplies the exception test cases described in the JSON specification.
     */
    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(Arguments.of("secure-resource", SecurityException.class), Arguments.of("://malformed-uri", IllegalArgumentException.class), Arguments.of("runtime-error-resource", RuntimeException.class));
    }

    @Test
    void getPropertyValue_whenResourceNotSet_returnsNullAndAddsError() {
        // given
        definer.setResource(null);
        try (MockedStatic<OptionHelper> optMock = Mockito.mockStatic(OptionHelper.class)) {
            optMock.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(anyString())).thenReturn(true);
            // when
            String result = definer.getPropertyValue();
            // then
            assertNull(result, "Result should be null when resource property is missing");
            verify(definer).addError("The \"resource\" property must be set.");
        }
    }

    @Test
    void getPropertyValue_whenResourceExists_returnsTrue() throws Exception {
        // given
        String resourceName = "some/resource.txt";
        definer.setResource(resourceName);
        try (MockedStatic<OptionHelper> optMock = Mockito.mockStatic(OptionHelper.class);
            MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            optMock.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(resourceName)).thenReturn(false);
            URL dummyUrl = new URL("file:/tmp/some/resource.txt");
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenReturn(dummyUrl);
            // when
            String result = definer.getPropertyValue();
            // then
            assertEquals("true", result, "Result should be \"true\" when the resource is found");
        }
    }

    @Test
    void getPropertyValue_whenResourceMissing_returnsFalse() {
        // given
        String resourceName = "missing/resource.txt";
        definer.setResource(resourceName);
        try (MockedStatic<OptionHelper> optMock = Mockito.mockStatic(OptionHelper.class);
            MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            optMock.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(resourceName)).thenReturn(false);
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resourceName)).thenReturn(null);
            // when
            String result = definer.getPropertyValue();
            // then
            assertEquals("false", result, "Result should be \"false\" when the resource is not found");
        }
    }

    /**
     * Parameterised test that checks the returned string for a variety of
     * resource inputs.  When the resource string is null / empty / whitespace
     * the method must log an error and return {@code null}.
     */
    @ParameterizedTest(name = "[{index}] resource=''{0}'' → expected=''{1}''")
    @MethodSource("normalCasesProvider")
    void getPropertyValue_normalCases(String resource, String expected) throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        definer.setResource(resource);
        try (MockedStatic<OptionHelper> optMock = Mockito.mockStatic(OptionHelper.class);
            MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            // Stub OptionHelper.isNullOrEmptyOrAllSpaces(...)
            if (resource == null) {
                optMock.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(null)).thenReturn(true);
            } else {
                boolean isEmpty = resource.trim().isEmpty();
                optMock.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(resource)).thenReturn(isEmpty);
            }
            // Stub Loader only when we expect the method to reach it
            if (expected != null) {
                if ("true".equals(expected)) {
                    URL dummyUrl = new URL("file:/tmp/dummy");
                    loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenReturn(dummyUrl);
                } else {
                    // expected == "false"
                    loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenReturn(null);
                }
            }
            // -----------------------------------------------------------------
            // Act
            // -----------------------------------------------------------------
            String result = definer.getPropertyValue();
            // -----------------------------------------------------------------
            // Assert
            // -----------------------------------------------------------------
            if (expected == null) {
                assertNull(result, "Result must be null when the resource property is unset");
                verify(definer).addError("The \"resource\" property must be set.");
            } else {
                assertEquals(expected, result, () -> "Result should be \"" + expected + "\" for resource '" + resource + "'");
                verify(definer, never()).addError(anyString());
            }
        }
    }

    /**
     * Ensures that any exception thrown by {@link Loader#getResourceBySelfClassLoader}
     * is propagated unchanged.
     */
    @ParameterizedTest(name = "[{index}] resource=''{0}'' throws {1}")
    @MethodSource("exceptionCasesProvider")
    void getPropertyValue_exceptionPropagation(String resource, Class<? extends Throwable> exceptionClass) throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        definer.setResource(resource);
        try (MockedStatic<OptionHelper> optMock = Mockito.mockStatic(OptionHelper.class);
            MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
            // OptionHelper must report that the value is *not* empty
            optMock.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(resource)).thenReturn(false);
            // Loader throws the required exception
            Throwable toThrow = exceptionClass.getDeclaredConstructor().newInstance();
            loaderMock.when(() -> Loader.getResourceBySelfClassLoader(resource)).thenThrow(toThrow);
            // -----------------------------------------------------------------
            // Act & Assert
            // -----------------------------------------------------------------
            assertThrows(exceptionClass, () -> definer.getPropertyValue(), () -> "Expected " + exceptionClass.getName() + " to be propagated");
            verify(definer, never()).addError(anyString());
        }
    }
}
