package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

class HostClassAndPropertyDouble_getHostClass_Test {

    /**
     * Instance under test
     */
    private HostClassAndPropertyDouble hostClassAndPropertyDouble;

    /**
     * Sample host class used for the positive test case
     */
    private static final Class<?> SAMPLE_HOST_CLASS = String.class;

    /**
     * Sample property name (value is irrelevant for getHostClass)
     */
    private static final String SAMPLE_PROPERTY_NAME = "sampleProperty";

    @BeforeEach
    void setupBeforeEach() {
        // The instance will be created in each test method as needed.
        // Keeping the field null here makes the intent explicit.
        hostClassAndPropertyDouble = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help garbage collection and avoid accidental reuse.
        hostClassAndPropertyDouble = null;
    }

    /**
     * Supplies test arguments for {@link #getHostClass_variousScenarios}.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the {@code Class<?>} to be used as the constructor argument</li>
     *   <li>the property name (any non‑null string)</li>
     *   <li>the expected result from {@code getHostClass()}</li>
     *   <li>a human‑readable description</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> hostClassProvider() throws ClassNotFoundException {
        return Stream.of(// Typical non‑null class
        Arguments.of(String.class, "someProperty", String.class, "Typical non‑null class"), // Primitive type class
        Arguments.of(int.class, "primitiveProperty", int.class, "Primitive type class"), // Interface type
        Arguments.of(List.class, "interfaceProperty", List.class, "Interface type class"), // Array class – need to obtain via Class.forName with JVM internal name
        Arguments.of(Class.forName("[Ljava.lang.String;"), "arrayProperty", Class.forName("[Ljava.lang.String;"), "Array class (String[])"), // Null host class
        Arguments.of(null, "nullHostClass", null, "Null host class"), // Empty property name – does not affect getHostClass()
        Arguments.of(LocalDateTime.class, "", LocalDateTime.class, "Empty property name"));
    }

    @Test
    @DisplayName("getHostClass() returns the class supplied to the constructor")
    void getHostClass_returnsSuppliedClass() {
        // given
        hostClassAndPropertyDouble = new HostClassAndPropertyDouble(SAMPLE_HOST_CLASS, SAMPLE_PROPERTY_NAME);
        // when
        Class<?> result = hostClassAndPropertyDouble.getHostClass();
        // then
        assertSame(SAMPLE_HOST_CLASS, result, "The host class returned by getHostClass() should be the same instance passed to the constructor");
    }

    @Test
    @DisplayName("getHostClass() returns null when the constructor was given a null host class")
    void getHostClass_returnsNullWhenHostClassIsNull() {
        // given
        hostClassAndPropertyDouble = new HostClassAndPropertyDouble(null, SAMPLE_PROPERTY_NAME);
        // when
        Class<?> result = hostClassAndPropertyDouble.getHostClass();
        // then
        assertNull(result, "getHostClass() should return null when the host class was constructed as null");
    }

    /**
     * Parameterized test that iterates over the different {@code hostClass}
     * values described in the JSON test‑case specification.
     *
     * @param hostClass   the {@code Class} object to pass to the constructor
     * @param property    the property name to pass to the constructor (irrelevant for the method under test)
     * @param expected    the expected result from {@code getHostClass()}
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("hostClassProvider")
    void getHostClass_variousScenarios(Class<?> hostClass, String property, Class<?> expected, String description) {
        // given – create the object with the supplied parameters
        hostClassAndPropertyDouble = new HostClassAndPropertyDouble(hostClass, property);
        // when – invoke the method under test
        Class<?> result = hostClassAndPropertyDouble.getHostClass();
        // then – verify the result matches the expectation
        if (expected == null) {
            assertNull(result, "Expected null host class for scenario: " + description);
        } else {
            assertSame(expected, result, "Expected the same Class instance for scenario: " + description);
        }
    }
}
