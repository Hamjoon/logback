package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertySetter_addComplexProperty_5_STest {

    // Simple bean with a List and a Map property – both are aggregation types
    public static class TestBean {
        private List<String> items = new ArrayList<>();
        private Map<String, String> entries = new HashMap<>();

        public List<String> getItems() {
            return items;
        }

        public void setItems(List<String> items) {
            this.items = items;
        }

        public Map<String, String> getEntries() {
            return entries;
        }

        public void setEntries(Map<String, String> entries) {
            this.entries = entries;
        }
    }

    @Test
    public void testAddComplexProperty() throws PropertySetterException {
        // arrange
        TestBean bean = new TestBean();

        // PropertySetter now expects a BeanDescriptionCache, not a Context
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(bean, cache);

        // act – add a single element to the List aggregation
        setter.addComplexProperty("items", "firstItem");
        setter.addComplexProperty("items", "secondItem");

        // act – add a key/value pair to the Map aggregation
        // Logback expects a Map.Entry for map aggregation
        Map.Entry<String, String> entry = new java.util.AbstractMap.SimpleEntry<>("key1", "value1");
        setter.addComplexProperty("entries", entry);
        entry = new java.util.AbstractMap.SimpleEntry<>("key2", "value2");
        setter.addComplexProperty("entries", entry);

        // assert – List property has been populated in order
        List<String> items = bean.getItems();
        assertThat("List size after two additions", items, hasSize(2));
        assertThat(items, contains("firstItem", "secondItem"));

        // assert – Map property contains both entries
        Map<String, String> map = bean.getEntries();
        assertThat("Map size after two additions", map.keySet(), hasSize(2));
        assertThat(map, hasEntry("key1", "value1"));
        assertThat(map, hasEntry("key2", "value2"));
    }
}
