package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PropertySetter_addBasicProperty_7_SBTest {

    /**
     * Simple bean that exposes an {@code addItem(String)} method.
     * The method stores the received value in an internal list so that we can
     * verify that {@link PropertySetter#addBasicProperty(String, String)} correctly
     * finds the adder method, converts the string argument and invokes it.
     */
    public static class TestBean {
        private final List<String> items = new ArrayList<>();

        public void addItem(String item) {
            items.add(item);
        }

        public List<String> getItems() {
            return items;
        }
    }

    @Test
    public void testAddBasicProperty() {
        // Arrange: a bean with an adder method and a PropertySetter for it.
        TestBean bean = new TestBean();

        // The PropertySetter constructor in this version expects a BeanDescriptionCache,
        // not a Context.  A fresh cache instance is sufficient for the test.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(bean, cache);

        // Act: add a basic property using the name that matches the adder method.
        setter.addBasicProperty("item", "firstValue");
        setter.addBasicProperty("item", "secondValue");

        // Assert: the bean's list must contain the values in the order they were added.
        List<String> items = bean.getItems();
        assertEquals("Two items should have been added", 2, items.size());
        assertEquals("firstValue", items.get(0));
        assertEquals("secondValue", items.get(1));

        // Also verify that a null string value is ignored (no exception, no addition).
        setter.addBasicProperty("item", null);
        assertEquals("Null value must not change the list size", 2, bean.getItems().size());
    }
}
