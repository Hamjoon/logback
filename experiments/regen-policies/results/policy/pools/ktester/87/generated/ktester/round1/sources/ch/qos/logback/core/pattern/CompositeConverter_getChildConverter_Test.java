package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompositeConverter_getChildConverter_Test {

    /**
     * Instance under test.
     */
    private TestCompositeConverter converter;

    /**
     * Mock child converter that will be injected into the {@code CompositeConverter}.
     */
    @Mock
    private Converter<Object> mockChildConverter;

    /**
     * A simple concrete subclass used only for testing.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        public String convert(Object event) {
            // No real conversion needed for the test – just return a constant.
            return "converted";
        }

        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for the test – just return the input.
            return in;
        }
    }

    /**
     * Minimal concrete {@link Converter} implementation used in test data.
     */
    private static class SimpleConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "simple";
        }
    }

    /**
     * Another concrete {@link Converter} implementation that overrides {@code toString}.
     */
    private static class AdvancedConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            return "advanced";
        }

        @Override
        public String toString() {
            return "AdvancedConverterInstance";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        converter = new TestCompositeConverter();
        // The mock is automatically initialised by MockitoExtension.
        // Ensure the converter starts with a null child (default state).
        assertNull(converter.getChildConverter(), "Pre‑condition: childConverter should be null before each test");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references to help GC and avoid accidental reuse.
        converter = null;
    }

    /**
     * Parameter source that yields pairs of (description, childConverter instance)
     * covering the different scenarios required by the JSON specification.
     */
    private static Stream<Arguments> childConverterProvider() {
        return Stream.of(// afterSet – a regular non‑mock converter
        Arguments.of("SimpleConverter instance", new SimpleConverter()), // afterSetNull – explicit null assignment
        Arguments.of("null child converter", null), // differentConverterImplementation – an advanced converter with custom toString()
        Arguments.of("AdvancedConverter instance", new AdvancedConverter()));
    }

    @Test
    @DisplayName("getChildConverter() returns the converter set via setChildConverter()")
    void testGetChildConverterReturnsSetInstance() {
        // given: a mock child converter is set on the composite converter
        converter.setChildConverter(mockChildConverter);
        // when: we retrieve the child converter
        Converter<Object> retrieved = converter.getChildConverter();
        // then: the retrieved instance is the same mock we set
        assertSame(mockChildConverter, retrieved, "getChildConverter() should return the exact instance supplied to setChildConverter()");
    }

    @Test
    @DisplayName("getChildConverter() returns null when no child has been set")
    void testGetChildConverterReturnsNullWhenUnset() {
        // given: no child converter has been set (verified in @BeforeEach)
        // when: we call getChildConverter()
        Converter<Object> retrieved = converter.getChildConverter();
        // then: the result should be null
        assertNull(retrieved, "getChildConverter() should return null when no child converter has been configured");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("childConverterProvider")
    @DisplayName("getChildConverter() returns exactly the instance supplied to setChildConverter()")
    void testGetChildConverterReturnsExactInstance(String description, Converter<Object> child) {
        // given: a specific child converter (or null) is set
        converter.setChildConverter(child);
        // when: we retrieve it
        Converter<Object> retrieved = converter.getChildConverter();
        // then: the retrieved reference must be the same as the one we set
        assertSame(child, retrieved, () -> "After setting childConverter to " + description + ", getChildConverter() must return the same instance");
    }

    @Test
    @DisplayName("Explicitly setting childConverter to null results in getChildConverter() returning null")
    void testSetChildConverterExplicitNull() {
        // given: a non‑null child is first set to ensure the setter actually clears it
        converter.setChildConverter(mockChildConverter);
        assertNotNull(converter.getChildConverter(), "Sanity check: child should be non‑null after first set");
        // when: we set the child to null
        converter.setChildConverter(null);
        // then: getChildConverter() must return null
        assertNull(converter.getChildConverter(), "Setting childConverter to null should make getChildConverter() return null");
    }
}