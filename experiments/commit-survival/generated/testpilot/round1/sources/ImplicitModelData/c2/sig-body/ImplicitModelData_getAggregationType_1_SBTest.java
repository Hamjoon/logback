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
        ImplicitModelData data = new ImplicitModelData(
                "myProp",
                "java.lang.String",
                null,               // PropertySetter is not needed for this test
                expected
        );
        assertEquals("Aggregation type should be the one set via the constructor",
                expected, data.getAggregationType());

        // Verify that a null aggregation type is handled correctly
        ImplicitModelData dataWithNull = new ImplicitModelData(
                "otherProp",
                "java.lang.Integer",
                null,
                null
        );
        assertNull("Aggregation type should be null when constructed with null",
                dataWithNull.getAggregationType());
    }
}
