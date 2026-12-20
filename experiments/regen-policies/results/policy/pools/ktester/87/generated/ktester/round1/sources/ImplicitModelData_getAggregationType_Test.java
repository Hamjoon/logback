package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImplicitModelData_getAggregationType_Test {

    // -----------------------------------------------------------------------
    @Mock
    PropertySetter // no behaviour needed for this test
    mockParentBean;

    private static final String PROPERTY_NAME = "someProperty";

    /**
     * Supplies the enum constants required by the parameterized test.
     */
    private static Stream<AggregationType> aggregationTypeProvider() {
        // The current Logback version only defines AS_BASIC_PROPERTY and AS_COMPLEX_PROPERTY
        return Stream.of(AggregationType.AS_BASIC_PROPERTY, AggregationType.AS_COMPLEX_PROPERTY);
    }

    // -----------------------------------------------------------------------
    @Test
    void getAggregationType_returnsAggregationTypeProvidedInConstructor() {
        // GIVEN
        AggregationType expected = AggregationType.AS_COMPLEX_PROPERTY;
        ImplicitModelData data = new ImplicitModelData(mockParentBean, expected, PROPERTY_NAME);
        // WHEN
        AggregationType actual = data.getAggregationType();
        // THEN
        assertEquals(expected, actual, "getAggregationType() should return the AggregationType supplied to the constructor");
    }

    @Test
    void getAggregationType_returnsDifferentValuesForDifferentConstructors() {
        // GIVEN
        AggregationType first = AggregationType.AS_BASIC_PROPERTY;
        AggregationType second = AggregationType.AS_COMPLEX_PROPERTY;
        ImplicitModelData firstData = new ImplicitModelData(mockParentBean, first, PROPERTY_NAME);
        ImplicitModelData secondData = new ImplicitModelData(mockParentBean, second, PROPERTY_NAME);
        // WHEN / THEN
        assertEquals(first, firstData.getAggregationType(), "First instance should return its own aggregation type");
        assertEquals(second, secondData.getAggregationType(), "Second instance should return its own aggregation type");
        assertNotEquals(firstData.getAggregationType(), secondData.getAggregationType(), "Two instances with different constructor arguments must not return the same aggregation type");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] aggregationType={0}")
    @MethodSource("aggregationTypeProvider")
    void getAggregationType_returnsConfiguredValue(AggregationType supplied) {
        // GIVEN
        ImplicitModelData data = new ImplicitModelData(mockParentBean, supplied, PROPERTY_NAME);
        // WHEN
        AggregationType result = data.getAggregationType();
        // THEN
        assertEquals(supplied, result, () -> "When the instance is created with aggregationType=" + supplied + ", getAggregationType() should return the same value.");
    }

    // -----------------------------------------------------------------------
    @Test
    void getAggregationType_returnsNullWhenFieldIsSetToNullViaReflection() throws Exception {
        // GIVEN: create an instance with a non‑null aggregation type
        ImplicitModelData data = new ImplicitModelData(mockParentBean, AggregationType.AS_BASIC_PROPERTY, PROPERTY_NAME);
        // Use reflection to bypass the final modifier and set the field to null
        Field aggField = ImplicitModelData.class.getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        // now the internal field is null
        aggField.set(data, null);
        // WHEN
        AggregationType result = data.getAggregationType();
        // THEN
        assertNull(result, "If the aggregationType field is null (e.g., set via reflection), " + "getAggregationType() must return null without throwing an exception.");
    }
}
