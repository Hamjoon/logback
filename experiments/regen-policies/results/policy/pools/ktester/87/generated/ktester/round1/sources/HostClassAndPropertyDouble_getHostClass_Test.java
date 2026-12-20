package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

class HostClassAndPropertyDouble_getHostClass_Test {

    /**
     * Instance used in the {@code @BeforeEach} setup.
     */
    private HostClassAndPropertyDouble subject;

    /**
     * A sample host class used for verification.
     */
    private static final Class<?> SAMPLE_CLASS = String.class;

    /**
     * Another sample host class used for a second test case.
     */
    private static final Class<?> ANOTHER_CLASS = Integer.class;

    @BeforeEach
    void setupBeforeEach() {
        // The default subject is created with a known class and property name.
        subject = new HostClassAndPropertyDouble(SAMPLE_CLASS, "someProperty");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to aid garbage collection (not strictly necessary).
        subject = null;
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * <ul>
     *   <li>Typical concrete class (String)</li>
     *   <li>Interface class (List)</li>
     *   <li>Array class (int[])</li>
     *   <li>Primitive class (int)</li>
     *   <li>Null host class</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideHostClassCases() {
        return Stream.of(// Typical case: concrete class
        Arguments.of(String.class, "someProperty", String.class), // Interface case
        Arguments.of(List.class, "listProperty", List.class), // Array class case
        Arguments.of(int[].class, "arrayProperty", int[].class), // Primitive type case
        Arguments.of(int.class, "primitiveProperty", int.class), // Null host class case
        Arguments.of(null, "nullHostClass", null));
    }

    @Test
    @DisplayName("getHostClass() returns the class supplied to the constructor")
    void getHostClass_returnsSuppliedClass() {
        // When
        Class<?> result = subject.getHostClass();
        // Then
        assertSame(SAMPLE_CLASS, result, "The host class returned by getHostClass() should be the exact instance passed to the constructor");
    }

    @Test
    @DisplayName("getHostClass() works with a different host class")
    void getHostClass_withDifferentClass() {
        // Given a different host class
        HostClassAndPropertyDouble anotherSubject = new HostClassAndPropertyDouble(ANOTHER_CLASS, "otherProperty");
        // When
        Class<?> result = anotherSubject.getHostClass();
        // Then
        assertSame(ANOTHER_CLASS, result, "The host class should match the class provided at construction time");
    }

    @Test
    @DisplayName("getHostClass() returns null when constructed with null host class")
    void getHostClass_whenHostClassIsNull() {
        // Given a subject with a null host class (the class does not guard against null)
        HostClassAndPropertyDouble nullHostSubject = new HostClassAndPropertyDouble(null, "nullProperty");
        // When
        Class<?> result = nullHostSubject.getHostClass();
        // Then
        assertNull(result, "When the host class is null, getHostClass() should return null");
    }

    @ParameterizedTest(name = "{index}: hostClass={0}, propertyName={1} => expected={2}")
    @MethodSource("provideHostClassCases")
    @DisplayName("getHostClass() returns the class supplied to the constructor for various inputs")
    void getHostClass_variousInputs(Class<?> hostClass, String propertyName, Class<?> expected) {
        // Arrange: create a fresh instance with the supplied parameters.
        HostClassAndPropertyDouble subject = new HostClassAndPropertyDouble(hostClass, propertyName);
        // Act
        Class<?> result = subject.getHostClass();
        // Assert
        if (expected == null) {
            assertNull(result, "Expected null when hostClass is null");
        } else {
            assertSame(expected, result, () -> "Expected getHostClass() to return the exact Class instance supplied to the constructor");
        }
    }
}
