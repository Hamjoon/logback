package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 */
public class PropertySetter_computeAggregationType_3_SBTest {

    // Simple bean with a collection, a map and a scalar property.
    public static class TestBean {
        private List<String> list = new ArrayList<>();
        private Map<String, Integer> map = new HashMap<>();
        private String name;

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

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testComputeAggregationType() {
        TestBean bean = new TestBean();
        Context context = new ContextBase();

        // PropertySetter now expects a BeanDescriptionCache as the first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter setter = new PropertySetter(cache, bean, context);

        // collection property → COLLECTION
        assertEquals(AggregationType.COLLECTION,
                setter.computeAggregationType("list"));

        // map property → MAP
        assertEquals(AggregationType.MAP,
                setter.computeAggregationType("map"));

        // scalar property → NOT_FOUND (not an aggregation)
        assertEquals(AggregationType.NOT_FOUND,
                setter.computeAggregationType("name"));

        // unknown property → NOT_FOUND
        assertEquals(AggregationType.NOT_FOUND,
                setter.computeAggregationType("doesNotExist"));
    }
}
