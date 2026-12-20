package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_computeAggregationType_3_STest {

    @Test
    public void testComputeAggregationType() {
        // PropertySetter can be instantiated with any bean and a (possibly null) Context.
        PropertySetter setter = new PropertySetter(new Object(), (Context) null);

        // 1. Names ending with "List" should be interpreted as a list aggregation.
        assertEquals(AggregationType.AS_LIST, setter.computeAggregationType("myList"));
        assertEquals(AggregationType.AS_LIST, setter.computeAggregationType("List")); // edge case: exact match

        // 2. Names ending with "Array" should be interpreted as an array aggregation.
        assertEquals(AggregationType.AS_ARRAY, setter.computeAggregationType("myArray"));
        assertEquals(AggregationType.AS_ARRAY, setter.computeAggregationType("Array")); // edge case

        // 3. Names ending with "Map" should be interpreted as a map aggregation.
        assertEquals(AggregationType.AS_MAP, setter.computeAggregationType("myMap"));
        assertEquals(AggregationType.AS_MAP, setter.computeAggregationType("Map")); // edge case

        // 4. Names that do not end with any of the recognised suffixes should not be aggregated.
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType("simpleProperty"));
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType("mylist")); // case‑sensitive check
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType(""));
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType(null));
    }
}
