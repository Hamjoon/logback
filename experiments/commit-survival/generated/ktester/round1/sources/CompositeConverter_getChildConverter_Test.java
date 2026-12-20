package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class CompositeConverter_getChildConverter_Test {

    /**
     * Instance of a concrete subclass of {@link CompositeConverter}.
     */
    private CompositeConverter<String> compositeConverter;

    /**
     * Mocked child converter used in the tests.
     */
    @Mock
    private Converter<String> mockChildConverter;

    /**
     * Simple concrete Converter used for testing.
     */
    private static class FirstTestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "first";
        }

        @Override
        public String toString() {
            return "FirstTestConverter";
        }
    }

    private static class SecondTestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "second";
        }

        @Override
        public String toString() {
            return "SecondTestConverter";
        }
    }

    private static class ThirdTestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            return "third";
        }

        @Override
        public String toString() {
            return "ThirdTestConverter";
        }
    }

    /**
     * Initialise Mockito annotations before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        MockitoAnnotations.openMocks(this);
        // Anonymous concrete implementation of the abstract class.
        compositeConverter = new CompositeConverter<String>() {

            @Override
            public String convert(String event) {
                // Not needed for these tests.
                return null;
            }

            @Override
            protected String transform(String event, String in) {
                // Not needed for these tests.
                return null;
            }

            @Override
            public String toString() {
                return "TestCompositeConverter";
            }
        };
    }

    @Test
    void getChildConverter_returnsNullWhenNotSet() {
        // Given: a freshly created CompositeConverter (setUp already performed)
        // When
        Converter<String> result = compositeConverter.getChildConverter();
        // Then
        assertNull(result, "Child converter should be null before it is set");
    }

    @Test
    void getChildConverter_returnsPreviouslySetConverter() {
        // Given
        compositeConverter.setChildConverter(mockChildConverter);
        // When
        Converter<String> result = compositeConverter.getChildConverter();
        // Then
        assertNotNull(result, "Child converter should not be null after being set");
        assertSame(mockChildConverter, result, "Returned child converter should be the same instance that was set");
    }

    @Test
    void getChildConverter_returnsNullAfterExplicitNullSet() {
        // Given: set a non‑null converter first
        compositeConverter.setChildConverter(mockChildConverter);
        // When: explicitly clear it
        compositeConverter.setChildConverter(null);
        // Then
        assertNull(compositeConverter.getChildConverter(), "Child converter should be null after setChildConverter(null) is called");
    }

    @Test
    void getChildConverter_returnsMostRecentWhenSetMultipleTimes() {
        // Given: two distinct converters
        Converter<String> first = new FirstTestConverter();
        Converter<String> second = new SecondTestConverter();
        // When: set first then second
        compositeConverter.setChildConverter(first);
        compositeConverter.setChildConverter(second);
        // Then
        assertSame(second, compositeConverter.getChildConverter(), "The most recently set converter should be returned");
    }

    @Test
    void getChildConverter_returnsSameInstanceWhenReassignedWithIdenticalReference() {
        // Given
        Converter<String> same = new FirstTestConverter();
        compositeConverter.setChildConverter(same);
        // When: assign the same reference again
        compositeConverter.setChildConverter(same);
        // Then
        assertSame(same, compositeConverter.getChildConverter(), "Re‑assigning the identical object should not change the stored reference");
    }

    @Test
    void childConverter_isInstanceSpecific_notSharedAcrossInstances() {
        // First CompositeConverter instance
        CompositeConverter<String> firstInstance = new CompositeConverter<String>() {

            @Override
            public String convert(String event) {
                return null;
            }

            @Override
            protected String transform(String event, String in) {
                return null;
            }

            @Override
            public String toString() {
                return "FirstInstance";
            }
        };
        // Second CompositeConverter instance
        CompositeConverter<String> secondInstance = new CompositeConverter<String>() {

            @Override
            public String convert(String event) {
                return null;
            }

            @Override
            protected String transform(String event, String in) {
                return null;
            }

            @Override
            public String toString() {
                return "SecondInstance";
            }
        };
        Converter<String> firstConv = new FirstTestConverter();
        Converter<String> secondConv = new SecondTestConverter();
        firstInstance.setChildConverter(firstConv);
        secondInstance.setChildConverter(secondConv);
        assertSame(firstConv, firstInstance.getChildConverter(), "First instance should return its own child converter");
        assertSame(secondConv, secondInstance.getChildConverter(), "Second instance should return its own child converter");
    }

    @Test
    void getChildConverter_acceptsAnotherCompositeConverterAsChild() {
        // Create a nested composite converter
        CompositeConverter<String> nested = new CompositeConverter<String>() {

            @Override
            public String convert(String event) {
                return null;
            }

            @Override
            protected String transform(String event, String in) {
                return null;
            }

            @Override
            public String toString() {
                return "NestedCompositeConverter";
            }
        };
        // Set it as the child of the outer converter
        compositeConverter.setChildConverter(nested);
        // Verify that the same instance is returned
        assertSame(nested, compositeConverter.getChildConverter(), "The nested CompositeConverter should be returned unchanged");
    }

    @Test
    void getChildConverter_returnsMockitoMockInstance() {
        // The mockChildConverter is already created by @Mock
        compositeConverter.setChildConverter(mockChildConverter);
        Converter<String> result = compositeConverter.getChildConverter();
        assertSame(mockChildConverter, result, "The mock converter set should be returned unchanged");
        // additionally verify that no interactions have occurred yet
        verifyNoInteractions(mockChildConverter);
    }

    @Test
    void getChildConverter_allowsReSettingAfterClearing() {
        // Clear first
        compositeConverter.setChildConverter(null);
        assertNull(compositeConverter.getChildConverter(), "After clearing, child should be null");
        // Set a new non‑null converter
        Converter<String> third = new ThirdTestConverter();
        compositeConverter.setChildConverter(third);
        assertSame(third, compositeConverter.getChildConverter(), "After clearing, a new converter should be settable and retrievable");
    }
}
