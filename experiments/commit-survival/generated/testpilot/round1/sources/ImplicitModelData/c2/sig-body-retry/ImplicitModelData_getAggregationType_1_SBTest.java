package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModelData_getAggregationType_1_SBTest {

    @Test
    public void testGetAggregationType() {
        // Verify that the aggregation type returned matches the one supplied to the constructor
        AggregationType expected = AggregationType.AS_COMPLEX_PROPERTY;

        // The constructor of ImplicitModelData expects (PropertySetter, AggregationType, String)
        ImplicitModelData data = new ImplicitModelData(
                null,               // PropertySetter is not needed for this test
                expected,
                "myProp"
        );

        assertEquals("Aggregation type should be the one set via the constructor",
                expected, data.getAggregationType());

        // Verify that a null aggregation type is handled correctly
        ImplicitModelData dataWithNull = new ImplicitModelData(
                null,
                null,
                "otherProp"
        );

        assertNull("Aggregation type should be null when constructed with null",
                dataWithNull.getAggregationType());
    }
}
