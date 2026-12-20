package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImplicitModelData_getAggregationType_Test {

    @Mock
    PropertySetter // dependency for ImplicitModelData
    mockParentBean;

    private ImplicitModelData dataWithAggregation;

    private ImplicitModelData dataWithNullAggregation;

    /**
     * a non‑null aggregation type used for the “happy‑path” tests
     */
    private AggregationType sampleAggregationType;

    @BeforeEach
    void setupBeforeEach() {
        // pick the first enum constant as a deterministic, non‑null value
        AggregationType[] values = AggregationType.values();
        sampleAggregationType = values.length > 0 ? values[0] : null;
        // Instances kept for backward‑compatibility with the original test methods
        dataWithAggregation = new ImplicitModelData(mockParentBean, sampleAggregationType, "someProperty");
        dataWithNullAggregation = new ImplicitModelData(mockParentBean, null, "anotherProperty");
    }

    /**
     * Supplies a stream of {@link AggregationType} values together with the
     * expected result (the same enum constant). The JSON test case lists three
     * distinct values.
     */
    private static Stream<Arguments> typicalAggregationProvider() {
        return Stream.of(AggregationType.values()).map(at -> Arguments.of(at, at));
    }

    @Test
    void getAggregationType_returnsProvidedAggregationType() {
        // GIVEN the ImplicitModelData was constructed with a non‑null aggregation type
        // WHEN the getter is invoked
        AggregationType result = dataWithAggregation.getAggregationType();
        // THEN the same enum constant is returned
        assertEquals(sampleAggregationType, result, "getAggregationType() should return the aggregation type supplied to the constructor");
    }

    @Test
    void getAggregationType_returnsNullWhenConstructedWithNull() {
        // GIVEN an ImplicitModelData whose aggregationType field is explicitly null
        ImplicitModelData data = new ImplicitModelData(mockParentBean, null, "property");
        // WHEN the getter is invoked
        AggregationType result = data.getAggregationType();
        // THEN the result should be null (no default substitution)
        assertNull(result, "getAggregationType() should return null when the constructor argument was null");
    }

    @ParameterizedTest(name = "[{index}] aggregationType={0}")
    @MethodSource("typicalAggregationProvider")
    void getAggregationType_returnsProvidedEnum(AggregationType input, AggregationType expected) {
        // GIVEN an ImplicitModelData constructed with a specific AggregationType
        ImplicitModelData data = new ImplicitModelData(mockParentBean, input, "property");
        // WHEN the getter is invoked
        AggregationType result = data.getAggregationType();
        // THEN the same enum constant is returned
        assertEquals(expected, result, () -> "Expected getAggregationType() to return the same enum constant that was supplied to the constructor");
    }

    @Test
    void getAggregationType_returnsNullWhenConstructedWithNull_original() {
        // GIVEN the ImplicitModelData was constructed with a null aggregation type
        // WHEN the getter is invoked
        AggregationType result = dataWithNullAggregation.getAggregationType();
        // THEN the result should be null
        assertNull(result, "getAggregationType() should return null when the constructor argument was null");
    }
}
