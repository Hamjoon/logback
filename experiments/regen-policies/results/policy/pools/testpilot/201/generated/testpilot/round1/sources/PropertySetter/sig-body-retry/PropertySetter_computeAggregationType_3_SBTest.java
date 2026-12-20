package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 */
public class PropertySetter_computeAggregationType_3_SBTest {

    // Simple bean with different property types
    public static class TestBean {
        private List<String> list;
        private Map<String, Integer> map;
        private String[] array;
        private String simple;

        public List<String> getList() {
            return list;
        }

        public void setList(List<String> list) {
            this.list = list;
        }

        public Map<String, Integer> getMap() {
            return map;
        }

        public void setMap(Map<String, Integer> map) {
            this.map = map;
        }

        public String[] getArray() {
            return array;
        }

        public void setArray(String[] array) {
            this.array = array;
        }

        public String getSimple() {
            return simple;
        }

        public void setSimple(String simple) {
            this.simple = simple;
        }
    }

    @Test
    public void testComputeAggregationType() {
        // Arrange: create a PropertySetter for the test bean.
        // PropertySetter now requires a BeanDescriptionCache instance as the first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new TestBean());

        // Act & Assert: verify aggregation type for each property name
        AggregationType listAgg = setter.computeAggregationType("list");
        assertEquals("A List property should be treated as an element aggregation",
                AggregationType.ELEMENT, listAgg);

        AggregationType mapAgg = setter.computeAggregationType("map");
        assertEquals("A Map property should be treated as a map aggregation",
                AggregationType.MAP, mapAgg);

        AggregationType arrayAgg = setter.computeAggregationType("array");
        assertEquals("An array property should be treated as an array aggregation",
                AggregationType.ARRAY, arrayAgg);

        AggregationType simpleAgg = setter.computeAggregationType("simple");
        assertNull("A non‑aggregatable property should return null", simpleAgg);
    }
}
