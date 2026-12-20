package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertySetter#setComplexProperty(String, Object)}.
 */
public class PropertySetter_setComplexProperty_8_STest {

    // Simple bean with a collection property
    public static class MyBean {
        private List<String> items = new ArrayList<>();
        private ChildBean child;

        public List<String> getItems() {
            return items;
        }

        public void setItems(List<String> items) {
            this.items = items;
        }

        public ChildBean getChild() {
            return child;
        }

        public void setChild(ChildBean child) {
            this.child = child;
        }
    }

    // Simple nested bean
    public static class ChildBean {
        private String name;

        public ChildBean() {}

        public ChildBean(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testSetComplexProperty() throws Exception {
        // Arrange
        MyBean bean = new MyBean();

        // PropertySetter now expects a BeanDescriptionCache as the first argument.
        // We can create a cache with a (possibly null) Context – the context is only used for logging.
        BeanDescriptionCache cache = new BeanDescriptionCache((Context) null);
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act – add two elements to the collection property "items"
        setter.setComplexProperty("items", "first");
        setter.setComplexProperty("items", "second");

        // Act – set a nested bean property "child"
        ChildBean child = new ChildBean("theChild");
        setter.setComplexProperty("child", child);

        // Assert collection handling
        List<String> items = bean.getItems();
        assertNotNull("Items list should not be null", items);
        assertEquals("Items list should contain two elements", 2, items.size());
        assertTrue("Items should contain 'first'", items.contains("first"));
        assertTrue("Items should contain 'second'", items.contains("second"));

        // Assert nested bean handling
        assertNotNull("Child bean should be set", bean.getChild());
        assertSame("Child bean instance should be the one supplied", child, bean.getChild());
        assertEquals("Child bean name should be preserved", "theChild", bean.getChild().getName());
    }
}
