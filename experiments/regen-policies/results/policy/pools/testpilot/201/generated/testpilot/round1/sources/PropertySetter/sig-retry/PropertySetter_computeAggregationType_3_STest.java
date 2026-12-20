package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 */
public class PropertySetter_computeAggregationType_3_STest {

    // A simple bean with different kinds of properties that the PropertySetter can inspect.
    public static class DummyBean {
        private List<String> items;          // should be recognised as a List aggregation
        private Map<String, String> map;    // should be recognised as a Map aggregation
        private String name;                // simple scalar – not an aggregation
        // No getter/setter for this field – used to test NOT_FOUND
        private int missing;
    }

    @Test
    public void testComputeAggregationType() {
        // Arrange: create a PropertySetter for the dummy bean.
        DummyBean bean = new DummyBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(bean, cache);

        // Act & Assert: verify the aggregation type for each property name.

        // 1. List property – should be recognised as AS_LIST.
        AggregationType listAgg = setter.computeAggregationType("items");
        assertEquals("Property 'items' should be recognised as a List aggregation",
                AggregationType.valueOf("AS_LIST"), listAgg);

        // 2. Map property – should be recognised as AS_MAP.
        AggregationType mapAgg = setter.computeAggregationType("map");
        assertEquals("Property 'map' should be recognised as a Map aggregation",
                AggregationType.valueOf("AS_MAP"), mapAgg);

        // 3. Simple scalar property – should be NOT_AGGREGATE.
        AggregationType scalarAgg = setter.computeAggregationType("name");
        assertEquals("Scalar property 'name' should not be treated as an aggregation",
                AggregationType.valueOf("NOT_AGGREGATE"), scalarAgg);

        // 4. Non‑existent property – should be NOT_FOUND.
        AggregationType missingAgg = setter.computeAggregationType("missing");
        assertEquals("Non‑existent property should be reported as NOT_FOUND",
                AggregationType.valueOf("NOT_FOUND"), missingAgg);
    }
}
