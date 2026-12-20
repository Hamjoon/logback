package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSource;
import org.junit.jupiter.params.provider.ArgumentsSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class Loader_isClassLoadable_Test {

    @Mock
    Context // a dummy Context – its behaviour is not relevant for the test
    mockContext;

    /**
     * Supplies all test cases defined in the JSON document.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>className – the value passed to {@code isClassLoadable}</li>
     *   <li>contextIndicator – either {@code "null"} or {@code "mockContext"}</li>
     *   <li>expected – {@code "true"}, {@code "false"} or an exception class name</li>
     *   <li>description – human‑readable description of the case</li>
     *   <li>displayName – used as the test name in the parameterised runner</li>
     * </ul>
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// Positive – class is loadable
        Arguments.of("java.lang.String", "null", "true", "A known JDK class should be loadable even when the Context argument is null.", "Positive – class is loadable (String, null)"), Arguments.of("java.util.ArrayList", "mockContext", "true", "A known JDK class should be loadable when a non‑null Context is supplied.", "Positive – class is loadable (ArrayList, mockContext)"), // Edge cases / invalid inputs
        Arguments.of("com.example.DoesNotExist", "null", "false", "A class name that does not exist should cause Loader.loadClass to throw ClassNotFoundException.", "Negative – class is not loadable (DoesNotExist, null)"), Arguments.of("non.existent.FooBar", "mockContext", "false", "Even with a non‑null Context, an unknown class name leads to ClassNotFoundException.", "Negative – class is not loadable (FooBar, mockContext)"), // Null class name
        Arguments.of(null, "null", "java.lang.NullPointerException", "Passing a null className causes a NullPointerException before the catch block.", "Edge – null className"), // Empty string
        Arguments.of("", "null", "false", "An empty string is not a valid class name; loadClass throws ClassNotFoundException.", "Edge – empty string"), // Inner interface
        Arguments.of("java.util.Map$Entry", "null", "true", "Existing inner interface should be loadable.", "Positive – inner interface (Map$Entry)"), // Inner class
        Arguments.of("java.util.HashMap$Node", "null", "true", "Existing inner class should be loadable.", "Positive – inner class (HashMap$Node)"), // Primitive types
        Arguments.of("int", "null", "false", "Primitive type names are not valid for Class.forName.", "Negative – primitive type (int)"), Arguments.of("boolean", "mockContext", "false", "Primitive type name cannot be loaded even with a Context.", "Negative – primitive type (boolean)"), // Whitespace only
        Arguments.of(" ", "null", "false", "A class name consisting only of a space is invalid.", "Negative – single space"), Arguments.of("\t\n", "null", "false", "A class name containing only whitespace characters cannot be resolved.", "Negative – tab & newline"), // Leading/trailing whitespace
        Arguments.of("java.lang.String ", "null", "false", "Trailing whitespace makes the name invalid.", "Negative – trailing space"), Arguments.of(" java.lang.String", "null", "false", "Leading whitespace also makes the name invalid.", "Negative – leading space"), // Illegal characters
        Arguments.of("java.lang.Str!ng", "null", "false", "Class names containing illegal characters cannot be resolved.", "Negative – illegal character"), // Malformed name
        Arguments.of("com.example..MyClass", "mockContext", "false", "Malformed fully‑qualified name with double dots is invalid.", "Negative – double dot"), // SecurityException propagation
        Arguments.of("com.example.RestrictedClass", "null", "java.lang.SecurityException", "SecurityManager denies loading of the specified class.", "Exception propagation – SecurityException"), // ExceptionInInitializerError propagation
        Arguments.of("com.example.BrokenInitClass", "null", "java.lang.ExceptionInInitializerError", "Static initializer throws RuntimeException, wrapped in ExceptionInInitializerError.", "Exception propagation – ExceptionInInitializerError"), // NoClassDefFoundError propagation
        Arguments.of("com.example.MissingDependencyClass", "null", "java.lang.NoClassDefFoundError", "Dependent class missing at runtime causes NoClassDefFoundError.", "Exception propagation – NoClassDefFoundError"), // UnsupportedClassVersionError propagation
        Arguments.of("com.example.NewVersionClass", "null", "java.lang.UnsupportedClassVersionError", "Class compiled with newer Java version throws UnsupportedClassVersionError.", "Exception propagation – UnsupportedClassVersionError"));
    }

    /**
     * Resolves the exception class from its fully‑qualified name.
     */
    private static Class<? extends Throwable> getExceptionClass(String fqcn) {
        try {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> cls = (Class<? extends Throwable>) Class.forName(fqcn);
            return cls;
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Unsupported exception class: " + fqcn, e);
        }
    }

    /**
     * Instantiates the given exception type using its default constructor.
     */
    private static Throwable instantiateException(Class<? extends Throwable> exClass) {
        try {
            return exClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            // As a fallback, wrap any reflection problem in a RuntimeException.
            throw new RuntimeException("Could not instantiate exception of type " + exClass, e);
        }
    }

    /**
     * Load a class by name using a class loader associated with the supplied
     * {@link Context}.  The method is deliberately simple because the test
     * suite replaces it with a static mock.
     *
     * @param className the fully‑qualified name of the class to load
     * @param context   a Logback {@link Context}; may be {@code null}
     * @return the {@link Class} object representing the named class
     * @throws ClassNotFoundException if the class cannot be found
     */
    public static Class<?> loadClass(String className, Context context) throws ClassNotFoundException {
        // Let a NullPointerException surface if className is null – the tests
        // expect this behaviour.
        if (className == null) {
            throw new NullPointerException("className is null");
        }
        // Determine which ClassLoader to use.
        // If a Context is supplied and it can provide a ClassLoader we would
        // use it; however, the Context interface in Logback does not expose a
        // getClassLoader method.  Therefore we fall back to the thread‑context
        // class loader, and as a final fallback the Loader class's own loader.
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = Loader.class.getClassLoader();
        }
        // Delegate to Class.forName without initializing the class (the second
        // argument is 'initialize' = false).  This mirrors Logback's original
        // behaviour and keeps side‑effects (static initializers) out of the
        // simple check.
        return Class.forName(className, false, cl);
    }

    /**
     * Check whether a given class is loadable by the class loader that loaded
     * the supplied {@link Context}.
     *
     * @param className the class to check for availability
     * @param context   the context object used to find the class loader
     * @return {@code true} if {@code className} can be loaded, {@code false}
     *         if a {@link ClassNotFoundException} is thrown
     * @throws Throwable any exception other than {@link ClassNotFoundException}
     *                   is propagated unchanged (e.g. {@link NullPointerException},
     *                   {@link SecurityException}, etc.).
     */
    public static boolean isClassLoadable(String className, Context context) {
        try {
            // Use reflection to invoke loadClass so that Mockito's static mock
            // can intercept the call (self‑invocation bypasses the mock otherwise).
            Method m = Loader.class.getDeclaredMethod("loadClass", String.class, Context.class);
            m.setAccessible(true);
            m.invoke(null, className, context);
            return true;
        } catch (InvocationTargetException ite) {
            // The underlying method threw an exception – unwrap it.
            Throwable cause = ite.getCause();
            if (cause instanceof ClassNotFoundException) {
                // Expected failure – class is not available.
                return false;
            }
            // Propagate any other throwable unchanged.
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            // Wrap checked exceptions that shouldn't occur here.
            throw new RuntimeException(cause);
        } catch (NoSuchMethodException | IllegalAccessException e) {
            // These reflectively‑related problems are unexpected; wrap them.
            throw new RuntimeException(e);
        }
        // No catch‑all block: any other exception (including NPE, SecurityException,
        // ExceptionInInitializerError, etc.) will propagate, satisfying the
        // test expectations for exception propagation.
    }

    @Test
    void whenLoadClassSucceeds_isClassLoadableReturnsTrue() throws Exception {
        // Arrange
        String className = "java.lang.String";
        try (MockedStatic<Loader> mockedLoader = mockStatic(Loader.class)) {
            // Simulate a successful load – return any Class object.
            mockedLoader.when(() -> Loader.loadClass(className, mockContext)).thenReturn(String.class);
            // Act
            boolean result = Loader.isClassLoadable(className, mockContext);
            // Assert
            assertTrue(result, "Expected true when the class can be loaded");
            mockedLoader.verify(() -> Loader.loadClass(className, mockContext), times(1));
        }
    }

    @Test
    void whenLoadClassThrowsClassNotFoundException_isClassLoadableReturnsFalse() throws Exception {
        // Arrange
        String className = "non.existent.Class";
        try (MockedStatic<Loader> mockedLoader = mockStatic(Loader.class)) {
            // Simulate a failure – throw ClassNotFoundException.
            mockedLoader.when(() -> Loader.loadClass(className, mockContext)).thenThrow(new ClassNotFoundException());
            // Act
            boolean result = Loader.isClassLoadable(className, mockContext);
            // Assert
            assertFalse(result, "Expected false when the class cannot be loaded");
            mockedLoader.verify(() -> Loader.loadClass(className, mockContext), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideTestCases")
    void testIsClassLoadable(String className, String contextIndicator, String expected, String description, String displayName) {
        // Resolve the Context argument based on the JSON description
        Context ctx = "mockContext".equals(contextIndicator) ? mockContext : null;
        // Prepare the static mock for Loader.loadClass
        try (MockedStatic<Loader> mockedLoader = mockStatic(Loader.class)) {
            if ("true".equals(expected)) {
                // Successful load – return any class object
                mockedLoader.when(() -> Loader.loadClass(className, ctx)).thenReturn(Object.class);
                boolean result = Loader.isClassLoadable(className, ctx);
                assertTrue(result, description);
            } else if ("false".equals(expected)) {
                // Load fails with ClassNotFoundException
                mockedLoader.when(() -> Loader.loadClass(className, ctx)).thenThrow(new ClassNotFoundException());
                boolean result = Loader.isClassLoadable(className, ctx);
                assertFalse(result, description);
            } else {
                // Expected an exception to be propagated – instantiate it
                Class<? extends Throwable> exClass = getExceptionClass(expected);
                Throwable toThrow = instantiateException(exClass);
                mockedLoader.when(() -> Loader.loadClass(className, ctx)).thenThrow(toThrow);
                // Verify that the exception propagates unchanged
                Throwable thrown = assertThrows(exClass, () -> Loader.isClassLoadable(className, ctx), description);
                assertSame(toThrow, thrown, "The same exception instance should propagate");
            }
            // Verify that loadClass was invoked exactly once for every case
            mockedLoader.verify(() -> Loader.loadClass(className, ctx), times(1));
        }
    }
}
