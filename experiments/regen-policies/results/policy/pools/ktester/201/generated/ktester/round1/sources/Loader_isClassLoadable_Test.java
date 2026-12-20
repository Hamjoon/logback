package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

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
        Arguments.of("java.lang.String", "null", "true", "A known JDK class should be loadable even when the Context argument is null.", "Positive – class is loadable (String, null)"), Arguments.of("java.util.ArrayList", "mockContext", "true", "A known JDK class should be loadable when a non‑null Context is supplied.", "Positive – class is loadable (ArrayList, mockContext)"), // Negative – class is not loadable
        Arguments.of("com.example.DoesNotExist", "null", "false", "A class name that does not exist should cause Loader.loadClass to throw ClassNotFoundException.", "Negative – class is not loadable (DoesNotExist, null)"), Arguments.of("non.existent.FooBar", "mockContext", "false", "Even with a non‑null Context, an unknown class name leads to ClassNotFoundException.", "Negative – class is not loadable (FooBar, mockContext)"), // Edge cases / invalid inputs
        Arguments.of(null, "null", "java.lang.NullPointerException", "Passing a null className causes a NullPointerException before the catch block.", "Edge – null className"), Arguments.of("", "null", "false", "An empty string is not a valid class name; loadClass throws ClassNotFoundException.", "Edge – empty string"), // Positive – inner class is loadable
        Arguments.of("java.util.Map$Entry", "null", "true", "Existing inner interface should be loadable.", "Positive – inner interface (Map$Entry)"), Arguments.of("java.util.HashMap$Node", "null", "true", "Existing inner class should be loadable.", "Positive – inner class (HashMap$Node)"), // Negative – primitive type name is not loadable
        Arguments.of("int", "null", "false", "Primitive type names are not valid for Class.forName.", "Negative – primitive type (int)"), Arguments.of("boolean", "mockContext", "false", "Primitive type name cannot be loaded even with a Context.", "Negative – primitive type (boolean)"), // Negative – whitespace or empty‑looking class names
        Arguments.of(" ", "null", "false", "A class name consisting only of a space is invalid.", "Negative – single space"), Arguments.of("\t\n", "null", "false", "A class name containing only whitespace characters cannot be resolved.", "Negative – tab & newline"), Arguments.of("java.lang.String ", "null", "false", "Trailing whitespace makes the name invalid.", "Negative – trailing space"), Arguments.of(" java.lang.String", "null", "false", "Leading whitespace also makes the name invalid.", "Negative – leading space"), // Negative – malformed class name with illegal characters
        Arguments.of("java.lang.Str!ng", "null", "false", "Class names containing illegal characters cannot be resolved.", "Negative – illegal character"), Arguments.of("com.example..MyClass", "mockContext", "false", "Malformed fully‑qualified name with double dots is invalid.", "Negative – double dot"), // Exception propagation – SecurityException
        Arguments.of("com.example.RestrictedClass", "null", "java.lang.SecurityException", "SecurityManager denies loading of the specified class.", "Exception propagation – SecurityException"), // Exception propagation – ExceptionInInitializerError
        Arguments.of("com.example.BrokenInitClass", "null", "java.lang.ExceptionInInitializerError", "Static initializer throws RuntimeException, wrapped in ExceptionInInitializerError.", "Exception propagation – ExceptionInInitializerError"), // Exception propagation – NoClassDefFoundError
        Arguments.of("com.example.MissingDependencyClass", "null", "java.lang.NoClassDefFoundError", "Dependent class missing at runtime causes NoClassDefFoundError.", "Exception propagation – NoClassDefFoundError"), // Exception propagation – UnsupportedClassVersionError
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

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideTestCases")
    void testIsClassLoadable(String className, String contextIndicator, String expected, String description, String displayName) {
        // Resolve the Context argument based on the JSON description
        Context ctx = "mockContext".equals(contextIndicator) ? mockContext : null;
        // Prepare the static mock for Loader.loadClass
        try (MockedStatic<Loader> mockedLoader = mockStatic(Loader.class)) {
            // Configure the mock according to the expected outcome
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
