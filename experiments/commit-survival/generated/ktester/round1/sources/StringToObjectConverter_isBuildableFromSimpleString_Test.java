package ch.qos.logback.core.joran.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.ContextAware;
import java.lang.reflect.Method;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringToObjectConverter_isBuildableFromSimpleString_Test {

    private StringToObjectConverter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new StringToObjectConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up instance reference.
        converter = null;
    }

    /**
     * Supplies a stream of classes for the parameterized test.
     */
    private static Stream<Class<?>> classProvider() {
        return Stream.of(String.class, Integer.class, List.class, Double.class);
    }

    @Test
    void isBuildableFromSimpleString_shouldReturnFalse() {
        // GIVEN – a newly created StringToObjectConverter (already set up in @BeforeEach)
        // WHEN
        boolean result = converter.isBuildableFromSimpleString();
        // THEN
        assertFalse(result, "isBuildableFromSimpleString() should return false as per current implementation");
    }

    @Test
    void isBuildableFromSimpleString_noSideEffect_afterCanBeBuilt() {
        // GIVEN – call the static method with a variety of classes.
        StringToObjectConverter.canBeBuiltFromSimpleString(String.class);
        StringToObjectConverter.canBeBuiltFromSimpleString(Integer.class);
        StringToObjectConverter.canBeBuiltFromSimpleString(List.class);
        // WHEN
        boolean result = converter.isBuildableFromSimpleString();
        // THEN
        assertFalse(result, "Calling canBeBuiltFromSimpleString() must not change the result of isBuildableFromSimpleString()");
    }

    @Test
    void isBuildableFromSimpleString_noSideEffect_afterConvertArg(@Mock ContextAware mockContext) {
        // GIVEN – invoke the static conversion helper with valid arguments.
        StringToObjectConverter.convertArg(mockContext, "someString", String.class);
        StringToObjectConverter.convertArg(mockContext, "123", Integer.class);
        // WHEN
        boolean result = converter.isBuildableFromSimpleString();
        // THEN
        assertFalse(result, "Calling convertArg(...) must not change the result of isBuildableFromSimpleString()");
    }

    @Test
    void isBuildableFromSimpleString_multipleInstances() {
        // GIVEN – two separate instances.
        StringToObjectConverter first = new StringToObjectConverter();
        StringToObjectConverter second = new StringToObjectConverter();
        // WHEN
        boolean firstResult = first.isBuildableFromSimpleString();
        boolean secondResult = second.isBuildableFromSimpleString();
        // THEN
        assertAll(() -> assertFalse(firstResult, "First instance should return false"), () -> assertFalse(secondResult, "Second instance should return false"));
    }

    @Test
    void isBuildableFromSimpleString_reflection() throws Exception {
        // GIVEN – obtain the method via reflection and make it accessible.
        Method method = StringToObjectConverter.class.getDeclaredMethod("isBuildableFromSimpleString");
        method.setAccessible(true);
        // WHEN
        boolean result = (boolean) method.invoke(converter);
        // THEN
        assertFalse(result, "Reflection invocation of isBuildableFromSimpleString() must still return false");
    }

    @Test
    void isBuildableFromSimpleString_nullInstance() {
        // GIVEN
        StringToObjectConverter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullConverter.isBuildableFromSimpleString(), "Invoking isBuildableFromSimpleString() on a null reference must throw NullPointerException");
    }

    @ParameterizedTest(name = "canBeBuiltFromSimpleString({0}) does not affect result")
    @MethodSource("classProvider")
    void isBuildableFromSimpleString_afterCanBeBuiltParameterized(Class<?> clazz) {
        // GIVEN – invoke static helper with the supplied class.
        StringToObjectConverter.canBeBuiltFromSimpleString(clazz);
        // WHEN
        boolean result = converter.isBuildableFromSimpleString();
        // THEN
        assertFalse(result, "After canBeBuiltFromSimpleString(" + clazz.getSimpleName() + ") the result must stay false");
    }
}