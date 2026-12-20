package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URL;
import java.net.MalformedURLException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Loader_getResourceBySelfClassLoader_Test {

    /**
     * Mocked static context for the Loader class
     */
    private MockedStatic<Loader> loaderStaticMock;

    /**
     * A dummy class‑loader that will be returned by Loader.getClassLoaderOfClass(..)
     */
    private ClassLoader dummyClassLoader;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock and the dummy class‑loader before each test.
        loaderStaticMock = Mockito.mockStatic(Loader.class);
        dummyClassLoader = mock(ClassLoader.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it into other tests.
        if (loaderStaticMock != null) {
            loaderStaticMock.close();
        }
    }

    /**
     * Supplies the test matrix defined in the JSON specification.
     */
//     private static Stream<Arguments> getResourceBySelfClassLoaderCases() {
//         return Stream.of(// known core JDK class file – should be found (non‑null)
//         Arguments.of("java/lang/String.class", ExpectedOutcome.NON_NULL, "core JDK class"), // non‑existent class – should be null
//         Arguments.of("java/lang/NonExistent.class", ExpectedOutcome.NULL, "non‑existent class"), // null resource – should throw NPE
//         Arguments.of(null, ExpectedOutcome.NPE, "null argument"), // empty string – class‑loader returns null
//         Arguments.of("", ExpectedOutcome.NULL, "empty string"), // leading slash – invalid for ClassLoader.getResource, should be null
//         Arguments.of("/java/lang/String.class", ExpectedOutcome.NULL, "leading slash"), // manifest – typically present, expect non‑null
//         Arguments.of("META-INF/MANIFEST.MF", ExpectedOutcome.NON_NULL, "manifest file"), // security‑manager scenario – class‑loader unavailable, fallback leads to null
//         Arguments.of("nonexistent/resource.txt", ExpectedOutcome.NULL, "security manager fallback"));
//     }

    /**
     * When the requested resource exists, {@code getResourceBySelfClassLoader}
     * should return the URL supplied by {@link Loader#getResource(String, ClassLoader)}.
     */
    @Test
    void shouldReturnUrlWhenResourceExists() throws MalformedURLException {
        // GIVEN
        final String resourceName = "test/resource.txt";
        final URL expectedUrl = new URL("file:/tmp/test/resource.txt");
        // Mock the internal static calls.
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
        loaderStaticMock.when(() -> Loader.getResource(resourceName, dummyClassLoader)).thenReturn(expectedUrl);
        // WHEN
        URL actual = Loader.getResourceBySelfClassLoader(resourceName);
        // THEN
        assertNotNull(actual, "Returned URL should not be null");
        assertEquals(expectedUrl, actual, "Returned URL should match the mocked URL");
        // Verify the internal static methods were invoked with the expected arguments.
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
        loaderStaticMock.verify(() -> Loader.getResource(resourceName, dummyClassLoader), times(1));
    }

    /**
     * When the requested resource cannot be found, {@code getResourceBySelfClassLoader}
     * should return {@code null}.
     */
    @Test
    void shouldReturnNullWhenResourceNotFound() {
        // GIVEN
        final String resourceName = "nonexistent/resource.txt";
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
        loaderStaticMock.when(() -> Loader.getResource(resourceName, dummyClassLoader)).thenReturn(null);
        // WHEN
        URL actual = Loader.getResourceBySelfClassLoader(resourceName);
        // THEN
        assertNull(actual, "Returned URL should be null when resource is not found");
        // Verify the internal static calls.
        loaderStaticMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
        loaderStaticMock.verify(() -> Loader.getResource(resourceName, dummyClassLoader), times(1));
    }

    /**
     * Verify that the method forwards the exact resource string it receives
     * to the underlying {@code Loader.getResource} implementation.
     */
    @Test
    void shouldForwardExactResourceString() {
        // GIVEN
        final String resourceName = "exact/path/resource.xml";
        loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
        // Return a dummy URL to keep the call chain happy.
        loaderStaticMock.when(() -> Loader.getResource(resourceName, dummyClassLoader)).thenReturn(null);
        // WHEN
        Loader.getResourceBySelfClassLoader(resourceName);
        // THEN
        // The verification above already checks that the exact same string was used.
        loaderStaticMock.verify(() -> Loader.getResource(eq(resourceName), eq(dummyClassLoader)), times(1));
    }

//     @ParameterizedTest(name = "[{index}] resource=''{0}'' → {2}")
//     @MethodSource("getResourceBySelfClassLoaderCases")
//     void testGetResourceBySelfClassLoader(String resource, ExpectedOutcome expected, String description) throws MalformedURLException {
//         // -----------------------------------------------------------------
//         // Common stubbing for the class‑loader retrieval.
//         // -----------------------------------------------------------------
//         if ("security manager fallback".equals(description)) {
//             // Simulate inability to obtain the Loader's class‑loader (return null).
//             loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(null);
//         } else {
//             loaderStaticMock.when(() -> Loader.getClassLoaderOfClass(Loader.class)).thenReturn(dummyClassLoader);
//         }
//         // -----------------------------------------------------------------
//         // Stub getResource according to the expected outcome.
//         // -----------------------------------------------------------------
//         switch(expected) {
//             case NON_NULL:
//                 // Return a dummy URL – the exact value is irrelevant.
//                 URL dummyUrl = new URL("file:/tmp/dummy");
//                 if ("security manager fallback".equals(description)) {
//                     loaderStaticMock.when(() -> Loader.getResource(eq(resource), isNull())).thenReturn(dummyUrl);
//                 } else {
//                     loaderStaticMock.when(() -> Loader.getResource(eq(resource), eq(dummyClassLoader))).thenReturn(dummyUrl);
//                 }
//                 break;
//             case NULL:
//                 if ("security manager fallback".equals(description)) {
//                     loaderStaticMock.when(() -> Loader.getResource(eq(resource), isNull())).thenReturn(null);
//                 } else {
//                     loaderStaticMock.when(() -> Loader.getResource(eq(resource), eq(dummyClassLoader))).thenReturn(null);
//                 }
//                 break;
//             case NPE:
//                 // Simulate the behaviour of ClassLoader#getResource(null) which throws NPE.
//                 if ("security manager fallback".equals(description)) {
//                     loaderStaticMock.when(() -> Loader.getResource(isNull(), isNull())).thenThrow(new NullPointerException("resource is null"));
//                 } else {
//                     loaderStaticMock.when(() -> Loader.getResource(isNull(), eq(dummyClassLoader))).thenThrow(new NullPointerException("resource is null"));
//                 }
//                 break;
//         }
//         // -----------------------------------------------------------------
//         // Execute and verify according to the expectation.
//         // -----------------------------------------------------------------
//         if (expected == ExpectedOutcome.NPE) {
//             assertThrows(NullPointerException.class, () -> Loader.getResourceBySelfClassLoader(resource), "Expected NullPointerException for resource = null");
//         } else {
//             URL result = Loader.getResourceBySelfClassLoader(resource);
//             if (expected == ExpectedOutcome.NON_NULL) {
//                 assertNotNull(result, "Expected a non‑null URL for resource: " + resource);
//             } else {
//                 assertNull(result, "Expected null for resource: " + resource);
//             }
//         }
//         // Verify that the static helpers were invoked exactly once.
//         loaderStaticMock.verify(() -> Loader.getClassLoaderOfClass(Loader.class), times(1));
//         if ("security manager fallback".equals(description)) {
//             loaderStaticMock.verify(() -> Loader.getResource(eq(resource), isNull()), times(1));
//         } else {
//             loaderStaticMock.verify(() -> Loader.getResource(eq(resource), eq(dummyClassLoader)), times(1));
//         }
//     }
}