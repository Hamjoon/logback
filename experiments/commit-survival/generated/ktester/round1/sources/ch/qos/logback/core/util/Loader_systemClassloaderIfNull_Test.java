package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Loader_systemClassloaderIfNull_Test {

    /**
     * Supplies all test cases described in the JSON document.
     *
     * <ul>
     *   <li>When {@code cl} is {@code null} → expect {@link ClassLoader#getSystemClassLoader()}.</li>
     *   <li>When {@code cl} is a newly created {@link URLClassLoader} → expect the same instance.</li>
     *   <li>When {@code cl} is the current thread's context class loader → expect the same instance.</li>
     *   <li>When {@code cl} is the JVM's system class loader → expect the same instance.</li>
     * </ul>
     *
     * @return a stream of {@link TestCase} objects.
     */
//     private static Stream<TestCase> systemClassloaderIfNullCases() {
//         ClassLoader system = ClassLoader.getSystemClassLoader();
//         ClassLoader threadTCL = Thread.currentThread().getContextClassLoader();
//         // empty URLClassLoader
//         ClassLoader urlLoader = new URLClassLoader(new URL[0]);
//         return Stream.of(new TestCase(null, system, "When the argument is null the method should fall back to the system class loader."), new TestCase(urlLoader, urlLoader, "When a non‑null URLClassLoader is supplied it must be returned unchanged."), new TestCase(threadTCL, threadTCL, "When the thread context class loader is supplied it must be returned unchanged."), new TestCase(system, system, "When the system class loader itself is supplied it must be returned unchanged."));
//     }

    @Test
    @DisplayName("systemClassloaderIfNull returns system class loader when argument is null")
    void whenArgumentIsNull_returnsSystemClassLoader() {
        // GIVEN
        ClassLoader input = null;
        // WHEN
        ClassLoader result = Loader.systemClassloaderIfNull(input);
        // THEN
        assertNotNull(result, "Resulting ClassLoader should not be null");
        assertSame(ClassLoader.getSystemClassLoader(), result, "When input is null the system ClassLoader must be returned");
    }

    @Test
    @DisplayName("systemClassloaderIfNull returns the supplied class loader when it is not null")
    void whenArgumentIsNonNull_returnsSameClassLoader() {
        // GIVEN
        ClassLoader customLoader = new ClassLoader() {
        };
        // WHEN
        ClassLoader result = Loader.systemClassloaderIfNull(customLoader);
        // THEN
        assertSame(customLoader, result, "When a non‑null ClassLoader is supplied it must be returned unchanged");
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("systemClassloaderIfNullCases")
//     @DisplayName("systemClassloaderIfNull behaves correctly for various inputs")
//     void systemClassloaderIfNull_behaviour(TestCase tc) {
//         // GIVEN
//         ClassLoader input = tc.input();
//         // WHEN
//         ClassLoader result = Loader.systemClassloaderIfNull(input);
//         // THEN
//         assertNotNull(result, "Resulting ClassLoader must never be null");
//         assertSame(tc.expected(), result, "Unexpected ClassLoader returned. Description: " + tc.description());
//     }
}