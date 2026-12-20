package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertySetter_addBasicProperty_7_STest {

    // Simple bean used for exercising PropertySetter#addBasicProperty
    public static class SimpleBean {
        private String name;
        private int count;
        private boolean active;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }
    }

    @Test
    public void testAddBasicProperty() throws Exception {
        // Arrange – create a bean and a PropertySetter for it
        SimpleBean bean = new SimpleBean();

        // PropertySetter now expects a BeanDescriptionCache (instead of a Context) in its constructor.
        // We can safely mock this dependency because the test does not rely on its internal behaviour.
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        PropertySetter setter = new PropertySetter(bean, mockCache);

        // Act & Assert – set a String property
        setter.addBasicProperty("name", "testName");
        assertEquals("testName", bean.getName());

        // Act & Assert – set an int property (conversion from String)
        setter.addBasicProperty("count", "123");
        assertEquals(123, bean.getCount());

        // Act & Assert – set a boolean property (conversion from String)
        setter.addBasicProperty("active", "true");
        assertTrue(bean.isActive());

        // Act & Assert – invalid conversion should raise PropertySetterException
        try {
            setter.addBasicProperty("count", "notANumber");
            fail("Expected PropertySetterException due to invalid integer conversion");
        } catch (PropertySetterException e) {
            // expected – verify that the cause is a NumberFormatException
            assertTrue(e.getCause() instanceof NumberFormatException);
        }

        // Act & Assert – unknown property name should also raise PropertySetterException
        try {
            setter.addBasicProperty("nonExistent", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // expected – message should contain the property name
            assertTrue(e.getMessage().contains("nonExistent"));
        }
    }
}
