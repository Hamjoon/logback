package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_computeAggregationType_3_STest {

    @Test
    public void testComputeAggregationType() {
        // PropertySetter now expects a BeanDescriptionCache (instead of a Context) as the second argument.
        PropertySetter setter = new PropertySetter(new Object(), new BeanDescriptionCache());

        // 1. Names ending with "List" should be interpreted as a list aggregation.
        assertAggregationType(setter.computeAggregationType("myList"), "LIST");
        assertAggregationType(setter.computeAggregationType("List"), "LIST"); // edge case: exact match

        // 2. Names ending with "Array" should be interpreted as an array aggregation.
        assertAggregationType(setter.computeAggregationType("myArray"), "ARRAY");
        assertAggregationType(setter.computeAggregationType("Array"), "ARRAY"); // edge case

        // 3. Names ending with "Map" should be interpreted as a map aggregation.
        assertAggregationType(setter.computeAggregationType("myMap"), "MAP");
        assertAggregationType(setter.computeAggregationType("Map"), "MAP"); // edge case

        // 4. Names that do not end with any of the recognised suffixes should not be aggregated.
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType("simpleProperty"));
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType("mylist")); // case‑sensitive check
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType(""));
        assertEquals(AggregationType.NOT_AGGREGATE, setter.computeAggregationType(null));
    }

    /**
     * Helper that checks the returned {@link AggregationType} contains the expected
     * suffix in its enum name (e.g. "LIST", "ARRAY", "MAP").
     */
    private void assertAggregationType(AggregationType actual, String expectedPart) {
        assertNotNull("Aggregation type should not be null", actual);
        assertTrue(
                "Expected aggregation type containing \"" + expectedPart + "\" but was " + actual,
                actual.name().contains(expectedPart)
        );
    }
}
