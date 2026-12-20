package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelData_getAggregationType_1_SBTest {

    @Test
    public void testGetAggregationType() throws Exception {
        // ImplicitModelData does not have a public no‑arg constructor.
        // Use the available constructor with nullable arguments.
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        // By default the aggregation type should be null
        assertNull("Aggregation type should be null before it is set", data.getAggregationType());

        // Use reflection to set the private field 'aggregationType'.
        // We obtain an enum constant without referring to a specific name,
        // so the test works even if the enum constants differ across versions.
        Field aggField = ImplicitModelData.class.getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        AggregationType anyValue = AggregationType.values().length > 0 ? AggregationType.values()[0] : null;
        aggField.set(data, anyValue);

        // Verify that the getter returns the value we injected
        assertEquals("Getter should return the value set via reflection", anyValue, data.getAggregationType());
    }
}
