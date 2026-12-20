package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 */
public class PropertySetter_computeAggregationType_2_STest {

    // Simple bean with various property types
    public static class SimpleBean {
        private String name;
        private List<String> tags;
        private List<NestedBean> nestedList;

        public SimpleBean() {
            this.tags = new ArrayList<>();
            this.nestedList = new ArrayList<>();
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<String> getTags() {
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public List<NestedBean> getNestedList() {
            return nestedList;
        }

        public void setNestedList(List<NestedBean> nestedList) {
            this.nestedList = nestedList;
        }
    }

    // Nested bean used to test aggregation as element
    public static class NestedBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testComputeAggregationType() {
        SimpleBean bean = new SimpleBean();

        // PropertySetter now requires a BeanDescriptionCache instance
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // 1. Simple (non‑collection) property → NOT_AGGREGATE
        AggregationType nameAgg = setter.computeAggregationType("name");
        assertEquals("Simple property should not be aggregatable",
                AggregationType.valueOf("NOT_AGGREGATE"), nameAgg);

        // 2. Collection of simple type (String) → AS_ATTRIBUTE
        AggregationType tagsAgg = setter.computeAggregationType("tags");
        assertEquals("Collection of simple type should aggregate as attribute",
                AggregationType.valueOf("AS_ATTRIBUTE"), tagsAgg);

        // 3. Collection of complex bean type → AS_ELEMENT
        AggregationType nestedAgg = setter.computeAggregationType("nestedList");
        assertEquals("Collection of complex bean should aggregate as element",
                AggregationType.valueOf("AS_ELEMENT"), nestedAgg);

        // 4. Non‑existent property → NOT_FOUND
        AggregationType missingAgg = setter.computeAggregationType("doesNotExist");
        assertEquals("Missing property should return NOT_FOUND",
                AggregationType.valueOf("NOT_FOUND"), missingAgg);
    }
}
