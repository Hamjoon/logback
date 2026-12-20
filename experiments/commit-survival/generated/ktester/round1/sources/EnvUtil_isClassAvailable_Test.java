import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isClassAvailable_Test {

    /**
     * A {@link ClassLoader} that throws a predefined {@link Throwable}
     * whenever {@code loadClass} is invoked.
     */
    static class ThrowingClassLoader extends ClassLoader {

        private final Throwable toThrow;

        ThrowingClassLoader(Throwable toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            if (toThrow instanceof ClassNotFoundException) {
                throw (ClassNotFoundException) toThrow;
            } else if (toThrow instanceof RuntimeException) {
                throw (RuntimeException) toThrow;
            } else if (toThrow instanceof Error) {
                throw (Error) toThrow;
            } else {
                // Wrap anything else in a RuntimeException (should not happen)
                throw new RuntimeException(toThrow);
            }
        }
    }

    /**
     * Supplies arguments for {@link #edgeCases_propagateExpectedException}.
     *
     * <p>Each entry corresponds to a test case described in the JSON input.
     */
//     private static Stream<Arguments> provideEdgeCaseArguments() {
//         // -----------------------------------------------------------------
//         // Null className – ClassLoader.loadClass(null) throws NPE
//         // -----------------------------------------------------------------
//         // Null callerClass – Loader.getClassLoaderOfClass(null) throws NPE
//         // -----------------------------------------------------------------
//         // Bootstrap class loader handling – Loader returns null => NPE
//         // -----------------------------------------------------------------
//         // SecurityException during class loading
//         // -----------------------------------------------------------------
//         // LinkageError (NoClassDefFoundError) during class loading
//         // -----------------------------------------------------------------
//         // Unexpected RuntimeException from class loader
//         // -----------------------------------------------------------------
//         return Stream.of(// Null className
//         Arguments.of("Null className should propagate NullPointerException", EnvUtil.class, null, new ThrowingClassLoader(new NullPointerException("className is null")), NullPointerException.class), // Null callerClass
//         Arguments.of("Null callerClass should propagate NullPointerException from Loader", null, "java.lang.String", null, NullPointerException.class), // Bootstrap class loader (null)
//         Arguments.of("Bootstrap class loader (null) should cause NullPointerException", Object.class, "java.lang.String", null, NullPointerException.class), // SecurityException from class loader
//         Arguments.of("SecurityException from class loader should propagate", EnvUtil.class, "com.example.AnyClass", new ThrowingClassLoader(new SecurityException("access denied")), SecurityException.class), // NoClassDefFoundError (LinkageError) from class loader
//         Arguments.of("NoClassDefFoundError (LinkageError) should propagate", EnvUtil.class, "com.example.BrokenClass", new ThrowingClassLoader(new NoClassDefFoundError("broken class")), NoClassDefFoundError.class), // IllegalStateException from class loader
//         Arguments.of("IllegalStateException from class loader should propagate", EnvUtil.class, "com.example.SomeClass", new ThrowingClassLoader(new IllegalStateException("illegal state")), IllegalStateException.class));
//     }

//     @Test
//     void whenClassExists_thenIsClassAvailableReturnsTrue() {
//         // GIVEN
//         Class<?> caller = EnvUtil.class;
//         String existingClassName = "java.lang.String";
//         // WHEN
//         boolean result = EnvUtil.isClassAvailable(caller, existingClassName);
//         // THEN
//         assertTrue(result, "Expected class '" + existingClassName + "' to be reported as available");
//     }

//     @Test
//     void whenClassDoesNotExist_thenIsClassAvailableReturnsFalse() {
//         // GIVEN
//         Class<?> caller = EnvUtil.class;
//         String missingClassName = "com.example.nonexistent.FooBarBaz";
//         // WHEN
//         boolean result = EnvUtil.isClassAvailable(caller, missingClassName);
//         // THEN
//         assertFalse(result, "Expected class '" + missingClassName + "' to be reported as unavailable");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("provideEdgeCaseArguments")
//     void edgeCases_propagateExpectedException(String description, Class<?> callerClass, String className, ClassLoader customClassLoader, Class<? extends Throwable> expectedException) {
//         // Mock the static Loader#getClassLoaderOfClass to return the supplied
//         // customClassLoader (or to throw an exception if callerClass is null).
//         try (MockedStatic<Loader> loaderMock = Mockito.mockStatic(Loader.class)) {
//             if (callerClass == null) {
//                 // Simulate Loader throwing NPE when callerClass is null
//                 loaderMock.when(() -> Loader.getClassLoaderOfClass(null)).thenThrow(new NullPointerException("callerClass is null"));
//             } else {
//                 // Normal path – return the customClassLoader (may be null)
//                 loaderMock.when(() -> Loader.getClassLoaderOfClass(callerClass)).thenReturn(customClassLoader);
//             }
//             // Act & Assert
//             if (expectedException != null) {
//                 Throwable thrown = assertThrows(expectedException, () -> EnvUtil.isClassAvailable(callerClass, className), description);
//                 assertNotNull(thrown, "Exception should not be null");
//             } else {
//                 // No exception expected – just evaluate the boolean result
//                 boolean result = EnvUtil.isClassAvailable(callerClass, className);
//                 // The exact boolean value is not relevant for this test case;
//                 // we only care that no exception was thrown.
//                 assertTrue(true, description);
//             }
//         }
//     }
}