package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_getPropertyName_Test {

    private HostClassAndPropertyDouble underTest;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the object under test with a known host class and property name.
        underTest = new HostClassAndPropertyDouble(String.class, "sampleProperty");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        underTest = null;
    }

    /**
     * Supplies a stream of arguments for {@link #getPropertyName_returnsExactValue}.
     *
     * <p>We deliberately include:</p>
     * <ul>
     *   <li>a regular non‑empty string</li>
     *   <li>an empty string (edge case)</li>
     *   <li>a {@code null} value (edge case)</li>
     *   <li>different host classes to prove that the host class does not affect the property name</li>
     * </ul>
     */
    private static Stream<Arguments> propertyNameProvider() {
        return Stream.of(Arguments.of(String.class, "propertyOne"), Arguments.of(Integer.class, "anotherProperty"), // empty string
        Arguments.of(Double.class, ""), // null property name
        Arguments.of(Long.class, null));
    }

    @Test
    void getPropertyName_returnsProvidedPropertyName() {
        // given – the instance is created in @BeforeEach with "sampleProperty"
        // when
        String result = underTest.getPropertyName();
        // then
        assertEquals("sampleProperty", result, "getPropertyName() should return the property name supplied to the constructor");
    }

    @Test
    void getPropertyName_returnsNullWhenConstructedWithNull() {
        // given
        HostClassAndPropertyDouble nullPropertyInstance = new HostClassAndPropertyDouble(Integer.class, null);
        // when
        String result = nullPropertyInstance.getPropertyName();
        // then
        assertNull(result, "getPropertyName() should return null when the property name is null");
    }

    /**
     * Parameterized test that checks the accessor for a variety of inputs,
     * including typical strings, an empty string and {@code null}.
     */
    @ParameterizedTest
    @MethodSource("propertyNameProvider")
    void getPropertyName_returnsExactValue(Class<?> hostClass, String propertyName) {
        // given – create a fresh instance with the supplied parameters
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        // when
        String actual = instance.getPropertyName();
        // then
        assertEquals(propertyName, actual, () -> String.format("Expected property name '%s' for host class %s", propertyName, hostClass));
    }
}