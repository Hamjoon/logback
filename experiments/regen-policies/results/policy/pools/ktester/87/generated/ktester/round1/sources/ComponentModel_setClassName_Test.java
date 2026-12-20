package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_setClassName_Test {

    private ComponentModel componentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference does not leak between tests.
        componentModel = null;
    }

    /**
     * Provides the different inputs defined in the JSON test matrix.
     *
     * @return a stream of arguments: (input className, expected result from getClassName())
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> classNameProvider() {
        return Stream.of(// Typical usage – a fully‑qualified class name.
        org.junit.jupiter.params.provider.Arguments.of("com.example.MyComponent", "com.example.MyComponent", "Typical usage: set a non‑empty, fully‑qualified class name and verify it is stored correctly."), // Edge case – empty string.
        org.junit.jupiter.params.provider.Arguments.of("", "", "Edge case: set an empty string; the field should contain the empty string without alteration."), // Null handling.
        org.junit.jupiter.params.provider.Arguments.of(null, null, "Null handling: the method should accept null and store it, allowing getClassName() to return null."));
    }

    @Test
    @DisplayName("setClassName should store the provided class name")
    void testSetClassNameStoresValue() {
        // given
        String expectedClassName = "ch.qos.logback.core.encoder.LayoutWrappingEncoder";
        // when
        componentModel.setClassName(expectedClassName);
        // then
        assertEquals(expectedClassName, componentModel.getClassName(), "The className field should be set to the value passed to setClassName");
    }

    @Test
    @DisplayName("setClassName should allow overwriting an existing class name")
    void testSetClassNameOverwritesPreviousValue() {
        // given
        String firstValue = "first.ClassName";
        String secondValue = "second.ClassName";
        componentModel.setClassName(firstValue);
        assertEquals(firstValue, componentModel.getClassName(), "Initial setClassName should store the first value");
        // when
        componentModel.setClassName(secondValue);
        // then
        assertEquals(secondValue, componentModel.getClassName(), "Subsequent call to setClassName should overwrite the previous value");
    }

    @Test
    @DisplayName("setClassName should accept null values")
    void testSetClassNameAcceptsNull() {
        // given
        componentModel.setClassName("some.Class");
        assertNotNull(componentModel.getClassName(), "Pre‑condition: className should be non‑null");
        // when
        componentModel.setClassName(null);
        // then
        assertNull(componentModel.getClassName(), "setClassName should allow null and store it as the className");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("classNameProvider")
    @DisplayName("setClassName should correctly handle various input values")
    void testSetClassNameVariousInputs(String inputClassName, String expectedClassName, String description) {
        // when
        componentModel.setClassName(inputClassName);
        // then
        assertEquals(expectedClassName, componentModel.getClassName(), () -> "After setClassName(" + inputClassName + "), getClassName() should return " + expectedClassName);
    }
}