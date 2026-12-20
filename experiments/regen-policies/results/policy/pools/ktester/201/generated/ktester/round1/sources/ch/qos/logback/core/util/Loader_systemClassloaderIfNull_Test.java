import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class Loader_systemClassloaderIfNull_Test {

    /**
     * Holds the JVM's system class loader for comparison.
     */
    private static ClassLoader systemClassLoader;

    class LocalCustomClassLoader extends ClassLoader {

        LocalCustomClassLoader() {
            super(null);
        }
    }

    /**
     * Simple custom class loader used in some tests.
     */
    static class CustomClassLoader extends ClassLoader {

        CustomClassLoader() {
            super(null);
        }
    }

//     class LocalCustomClassLoader extends ClassLoader {

        LocalCustomClassLoader() {
            super(null);
        }
    }

    /**
     * Simple custom class loader used in some tests.
     */
    @BeforeAll
    static void setupBeforeAll() {
        systemClassLoader = ClassLoader.getSystemClassLoader();
    }

    /**
     * Supplies a range of non‑null ClassLoader instances:
     * <ul>
     *   <li>URLClassLoader with an empty URL array</li>
     *   <li>The JVM's system ClassLoader itself</li>
     *   <li>A user‑defined subclass of ClassLoader</li>
     * </ul>
     */
    private static Stream<Arguments> nonNullClassLoadersProvider() {
        // 1. Empty URLClassLoader
        ClassLoader urlCl = new URLClassLoader(new URL[0]);
        // 2. System ClassLoader (already captured)
        ClassLoader sysCl = systemClassLoader;
        // 3. Custom subclass
        class LocalCustomClassLoader extends ClassLoader {

            LocalCustomClassLoader() {
                super(null);
            }
        }
        ClassLoader customCl = new LocalCustomClassLoader();
        return Stream.of(Arguments.of(urlCl, "Empty URLClassLoader"), Arguments.of(sysCl, "System ClassLoader"), Arguments.of(customCl, "Custom subclass of ClassLoader"));
    }

//     @Test
//     @DisplayName("systemClassloaderIfNull returns the system ClassLoader when argument is null")
//     void returnsSystemClassLoaderWhenArgumentIsNull() {
//         // given: a null ClassLoader
//         ClassLoader input = null;
//         // when: the method under test is invoked
//         ClassLoader result = Loader.systemClassloaderIfNull(input);
//         // then: the result should be the JVM's system class loader
//         assertSame(systemClassLoader, result, "Expected the system class loader to be returned when input is null");
//     }

//     @Test
//     @DisplayName("systemClassloaderIfNull returns the supplied ClassLoader when it is not null")
//     void returnsSuppliedClassLoaderWhenArgumentIsNotNull() {
//         // given: a mock ClassLoader instance
//         ClassLoader mockLoader = mock(ClassLoader.class);
//         // when: the method under test is invoked with the mock
//         ClassLoader result = Loader.systemClassloaderIfNull(mockLoader);
//         // then: the same instance should be returned
//         assertSame(mockLoader, result, "Expected the supplied class loader to be returned when it is not null");
//     }

//     @ParameterizedTest(name = "systemClassloaderIfNull returns the same instance for {1}")
//     @MethodSource("nonNullClassLoadersProvider")
//     @DisplayName("systemClassloaderIfNull returns the supplied non‑null ClassLoader unchanged")
//     void returnsSuppliedNonNullClassLoader(ClassLoader input, String description) {
//         // when: invoking the method with a concrete non‑null ClassLoader
//         ClassLoader result = Loader.systemClassloaderIfNull(input);
//         // then: the exact same instance must be returned
//         assertSame(input, result, () -> "Expected the same instance to be returned for " + description);
//     }

//     @Test
//     @DisplayName("systemClassloaderIfNull propagates SecurityException when access to system ClassLoader is denied")
//     void nullArgumentTriggersSecurityExceptionWhenSystemClassLoaderIsForbidden() {
//         // Preserve the original SecurityManager so we can restore it after the test.
//         SecurityManager originalSm = System.getSecurityManager();
//         // A SecurityManager that throws SecurityException for the "getClassLoader" permission.
//         SecurityManager restrictiveSm = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything except the specific RuntimePermission used by ClassLoader.getSystemClassLoader()
//                 if ("getClassLoader".equals(perm.getName())) {
//                     throw new SecurityException("Access to system ClassLoader denied by test SecurityManager");
//                 }
//                 // For all other permissions, do nothing (default permissive behavior).
//             }
//         };
//         try {
//             System.setSecurityManager(restrictiveSm);
//             // given: a null ClassLoader argument
//             ClassLoader input = null;
//             // when / then: the call should throw SecurityException
//             SecurityException thrown = assertThrows(SecurityException.class, () -> Loader.systemClassloaderIfNull(input), "Expected SecurityException when system ClassLoader access is denied");
//             assertTrue(thrown.getMessage().contains("Access to system ClassLoader denied"), "Exception message should indicate the denied permission");
//         } finally {
//             // Restore the original SecurityManager to avoid side‑effects for other tests.
//             System.setSecurityManager(originalSm);
//         }
//     }
}