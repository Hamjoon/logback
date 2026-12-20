package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Loader_systemClassloaderIfNull_Test {

    // but the fields are kept for possible future extensions.
    private ClassLoader mockClassLoader;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock ClassLoader that could be used in future test cases.
        mockClassLoader = mock(ClassLoader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid any unintended interactions between tests.
        if (mockClassLoader != null) {
            clearInvocations(mockClassLoader);
        }
    }

    static Stream<ClassLoader> nullArgumentProvider() {
        return Stream.of((ClassLoader) null);
    }

    static Stream<Arguments> nonNullArgumentProvider() {
        // a custom mock ClassLoader
        ClassLoader customLoader = mock(ClassLoader.class);
        // the JVM's system ClassLoader
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        return Stream.of(Arguments.of(customLoader, "custom ClassLoader"), Arguments.of(systemLoader, "system ClassLoader"));
    }

    @Test
    @DisplayName("systemClassloaderIfNull returns the same ClassLoader when it is not null")
    void whenClassLoaderIsNotNull_thenReturnSameInstance() {
        // GIVEN: a non‑null ClassLoader (mocked)
        ClassLoader input = mockClassLoader;
        // WHEN: the method under test is invoked
        ClassLoader result = Loader.systemClassloaderIfNull(input);
        // THEN: the returned instance should be exactly the same as the input
        assertSame(input, result, "Expected the method to return the original ClassLoader when it is not null");
    }

    @Test
    @DisplayName("systemClassloaderIfNull returns the system ClassLoader when input is null")
    void whenClassLoaderIsNull_thenReturnSystemClassLoader() {
        // GIVEN: a null ClassLoader
        ClassLoader input = null;
        ClassLoader expected = ClassLoader.getSystemClassLoader();
        // WHEN: the method under test is invoked
        ClassLoader result = Loader.systemClassloaderIfNull(input);
        // THEN: the returned instance should be the system class loader
        assertSame(expected, result, "Expected the method to return the system ClassLoader when the input is null");
    }

    /**
     * When a non‑null {@link ClassLoader} is supplied, the method must return
     * the exact same instance, regardless of whether it is a custom loader
     * or already the system loader.
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("nonNullArgumentProvider")
    void whenClassLoaderIsNonNull_thenReturnSameInstance(ClassLoader input, String description) {
        // WHEN: invoking the method under test
        ClassLoader result = Loader.systemClassloaderIfNull(input);
        // THEN: the returned instance should be identical to the input
        assertSame(input, result, "Expected the same instance for " + description);
    }
}
