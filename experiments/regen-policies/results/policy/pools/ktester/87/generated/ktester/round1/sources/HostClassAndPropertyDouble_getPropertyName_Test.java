package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_getPropertyName_Test {

    private HostClassAndPropertyDouble hostClassAndPropertyDouble;

    private HostClassAndPropertyDouble hostClassAndPropertyDoubleWithNull;

    @BeforeEach
    void setupBeforeEach() {
        // Normal instance with a non‑null property name
        hostClassAndPropertyDouble = new HostClassAndPropertyDouble(String.class, "myProperty");
        // Instance where the property name is null (allowed by the constructor)
        hostClassAndPropertyDoubleWithNull = new HostClassAndPropertyDouble(Integer.class, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse
        hostClassAndPropertyDouble = null;
        hostClassAndPropertyDoubleWithNull = null;
    }

    /**
     * Provides a stream of arguments for {@link #getPropertyName_parameterised(Class, String, String, String)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>host class (as {@link Class})</li>
     *   <li>property name supplied to the constructor</li>
     *   <li>expected value returned by {@code getPropertyName()}</li>
     *   <li>human‑readable description (used as assertion message)</li>
     * </ul>
     */
    private static Stream<Arguments> provideGetPropertyNameCases() {
        // Very long property name (1,024 characters) – using 'a' repeated 1024 times
        String longProperty = "a".repeat(1024);
        return Stream.of(// Typical case
        Arguments.of(String.class, "simpleProperty", "simpleProperty", "Typical case: the method should return the exact property name that was supplied to the constructor."), // Empty string (boundary case)
        Arguments.of(Integer.class, "", "", "Boundary case with an empty string – the method must return the empty string unchanged."), // Leading/trailing whitespace
        Arguments.of(List.class, "   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   ", "String containing leading and trailing whitespace should be returned verbatim."), // Unicode characters (Chinese)
        Arguments.of(Object.class, "属性名含有中文", "属性名含有中文", "Unicode characters (Chinese) are supported and must be returned unchanged."), // Null property name
        Arguments.of(Boolean.class, null, null, "Null property name – the getter should simply return null without throwing."), // Very long property name
        Arguments.of(Double.class, longProperty, longProperty, "Very long property name (1,024 characters) to verify that the method handles large strings correctly."));
    }

    @Test
    void getPropertyName_returnsSuppliedValue() {
        // given – instance created in @BeforeEach
        // when
        String result = hostClassAndPropertyDouble.getPropertyName();
        // then
        assertEquals("myProperty", result, "getPropertyName() should return the property name supplied to the constructor");
    }

    @Test
    void getPropertyName_returnsNullWhenConstructedWithNull() {
        // given – instance created in @BeforeEach with null property name
        // when
        String result = hostClassAndPropertyDoubleWithNull.getPropertyName();
        // then
        assertNull(result, "getPropertyName() should return null when the property name supplied to the constructor is null");
    }

    @ParameterizedTest(name = "{index}: [{3}]")
    @MethodSource("provideGetPropertyNameCases")
    void getPropertyName_parameterised(Class<?> hostClass, String propertyName, String expected, String description) {
        // given – a fresh instance for each argument set
        HostClassAndPropertyDouble instance = new HostClassAndPropertyDouble(hostClass, propertyName);
        // when
        String actual = instance.getPropertyName();
        // then
        assertEquals(expected, actual, description);
    }
}