package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImplicitModelDataForComplexProperty_getNestedComplexProperty_Test {

    // Mocks for constructor dependencies
    @Mock
    PropertySetter mockParentBean;

    @Mock
    AggregationType mockAggregationType;

    // Instance under test
    ImplicitModelDataForComplexProperty imd;

    /**
     * Simple POJO used to verify that user‑defined objects are stored and
     * returned without modification.
     */
    private static class CustomData {

        private final String name;

        private final int value;

        CustomData(String name, int value) {
            this.name = name;
            this.value = value;
        }

        // Getters are not required for the test but are provided for completeness
        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension, but explicit init is safe)
        MockitoAnnotations.openMocks(this);
        // Create the object under test with mocked dependencies
        imd = new ImplicitModelDataForComplexProperty(mockParentBean, mockAggregationType, "testProperty");
    }

    /**
     * Supplies a range of objects to be stored and retrieved.
     */
    private static Stream<Arguments> provideVariousValues() {
        // Simple String
        String simpleString = "simpleString";
        // Integer value
        Integer intValue = 42;
        // Custom user‑defined object
        CustomData custom = new CustomData("custom", 100);
        // Mutable collection
        List<String> mutableList = new ArrayList<>(Arrays.asList("a", "b", "c"));
        return Stream.of(Arguments.of(simpleString, "simple String"), Arguments.of(intValue, "Integer value"), Arguments.of(custom, "CustomData instance"), Arguments.of(mutableList, "Mutable List"));
    }

    @Test
    @DisplayName("Getter returns null when no nested complex property has been set")
    void testGetNestedComplexPropertyInitiallyNull() {
        // Given – a freshly constructed ImplicitModelDataForComplexProperty (handled in @BeforeEach)
        // When
        Object result = imd.getNestedComplexProperty();
        // Then
        assertNull(result, "Initially nestedComplexProperty should be null");
    }

    @Test
    @DisplayName("Getter returns the object that was set via the setter")
    void testGetNestedComplexPropertyAfterSet() {
        // Given
        Object dummyNestedObject = new Object();
        // When
        imd.setNestedComplexProperty(dummyNestedObject);
        Object result = imd.getNestedComplexProperty();
        // Then
        assertSame(dummyNestedObject, result, "Getter should return the exact instance that was set via the setter");
    }

    @ParameterizedTest(name = "[{index}] Getter should return the same {1}")
    @MethodSource("provideVariousValues")
    @DisplayName("Getter returns the exact object that was set (various types)")
    void testGetNestedComplexPropertyWithVariousTypes(Object valueToSet, String description) {
        // When
        imd.setNestedComplexProperty(valueToSet);
        Object result = imd.getNestedComplexProperty();
        // Then
        assertSame(valueToSet, result, "Getter should return the same instance for " + description);
    }

    @Test
    @DisplayName("Getter returns null after a non‑null value has been overwritten with null")
    void testGetNestedComplexPropertyResetToNull() {
        // Given: set a non‑null value first
        imd.setNestedComplexProperty("firstValue");
        // When: overwrite with null
        imd.setNestedComplexProperty(null);
        Object result = imd.getNestedComplexProperty();
        // Then
        assertNull(result, "Getter should return null after the property is set to null");
    }

    @Test
    @DisplayName("Setting the same instance twice does not alter the stored reference")
    void testSetSameInstanceTwice() {
        // Given
        String sameInstance = "sameInstance";
        // When: set the same object twice
        imd.setNestedComplexProperty(sameInstance);
        imd.setNestedComplexProperty(sameInstance);
        Object result = imd.getNestedComplexProperty();
        // Then
        assertSame(sameInstance, result, "Getter should still return the original instance after setting it twice");
    }
}
