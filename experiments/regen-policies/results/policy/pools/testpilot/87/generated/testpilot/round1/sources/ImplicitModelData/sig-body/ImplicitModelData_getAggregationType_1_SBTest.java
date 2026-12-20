package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelData_getAggregationType_1_SBTest {

    @Test
    public void testGetAggregationType() throws Exception {
        // Create an instance using the public no‑arg constructor
        ImplicitModelData data = new ImplicitModelData();

        // By default the aggregation type should be null
        assertNull("Aggregation type should be null before it is set", data.getAggregationType());

        // Use reflection to set the private field 'aggregationType'
        Field aggField = ImplicitModelData.class.getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        aggField.set(data, AggregationType.AS_ELEMENT);

        // Verify that the getter returns the value we injected
        assertEquals("Getter should return the value set via reflection",
                AggregationType.AS_ELEMENT, data.getAggregationType());
    }
}
