package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImplicitModelData_getAggregationType_Test {

    // -----------------------------------------------------------------------
    @Mock
    PropertySetter // mocked – its behaviour is irrelevant for this test
    mockParentBean;

    private ImplicitModelData dataWithNonNullAgg;

    private ImplicitModelData dataWithNullAgg;

    @BeforeEach
    void setupBeforeEach() {
        // Create an instance with a concrete (non‑null) AggregationType
        // The only enum constant guaranteed to exist in all Logback versions is AS_BASIC_PROPERTY
        AggregationType nonNullAgg = AggregationType.AS_BASIC_PROPERTY;
        dataWithNonNullAgg = new ImplicitModelData(mockParentBean, nonNullAgg, "someProperty");
        // Create an instance where the aggregation type is null
        dataWithNullAgg = new ImplicitModelData(mockParentBean, null, "someProperty");
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("getAggregationType() returns the AggregationType supplied to the constructor")
    void testGetAggregationTypeReturnsProvidedValue() {
        // When
        AggregationType result = dataWithNonNullAgg.getAggregationType();
        // Then
        assertNotNull(result, "AggregationType should not be null");
        assertEquals(AggregationType.AS_BASIC_PROPERTY, result, "The returned AggregationType must be the same as the one passed to the constructor");
    }

    @Test
    @DisplayName("getAggregationType() returns null when the constructor was given a null AggregationType")
    void testGetAggregationTypeReturnsNullWhenConstructedWithNull() {
        // When
        AggregationType result = dataWithNullAgg.getAggregationType();
        // Then
        assertNull(result, "AggregationType should be null when constructed with a null value");
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Multiple calls to getAggregationType() return the same enum constant")
    void testGetAggregationTypeMultipleCallsConsistency() {
        // Given
        ImplicitModelData data = new ImplicitModelData(null, AggregationType.AS_BASIC_PROPERTY, "basicProp");
        // When
        AggregationType firstCall = data.getAggregationType();
        AggregationType secondCall = data.getAggregationType();
        // Then
        assertEquals(AggregationType.AS_BASIC_PROPERTY, firstCall, "First call should return the aggregation type supplied to the constructor.");
        assertEquals(firstCall, secondCall, "Second call must return the identical enum constant, confirming no state change.");
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("Calling getAggregationType() on a null ImplicitModelData reference throws NullPointerException")
    void testGetAggregationTypeOnNullInstance() {
        // Given
        ImplicitModelData nullData = null;
        // When / Then
        // Use a lambda so that the NullPointerException is thrown during execution,
        // not while creating the method reference.
        assertThrows(NullPointerException.class, () -> nullData.getAggregationType(), "Calling getAggregationType() on a null reference should throw NullPointerException.");
    }
}
