package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_setComplexProperty_7_STest {

    // Simple bean hierarchy used for the test
    public static class Parent {
        private Child child;

        public Child getChild() {
            return child;
        }

        public void setChild(Child child) {
            this.child = child;
        }
    }

    public static class Child {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testSetComplexProperty() throws PropertySetterException {
        // Arrange: create a ContextAwareBase (required for BeanDescriptionCache)
        ContextAwareBase context = new ContextAwareBase() {};

        // Create the BeanDescriptionCache used by PropertySetter
        BeanDescriptionCache cache = new BeanDescriptionCache(context);

        // Create target object and the PropertySetter
        Parent parent = new Parent();
        PropertySetter setter = new PropertySetter(cache, parent);

        // Act 1: set a valid complex property
        Child child = new Child();
        child.setName("inner");
        setter.setComplexProperty("child", child);

        // Assert 1: the property has been set correctly
        assertSame("The child property should be set to the supplied instance", child, parent.getChild());
        assertEquals("The child's name should be preserved", "inner", parent.getChild().getName());

        // Act 2: attempt to set a non‑existent complex property
        try {
            setter.setComplexProperty("nonExistent", new Object());
            fail("Expected PropertySetterException for an unknown property name");
        } catch (PropertySetterException e) {
            // Expected path – verify the message mentions the missing property
            assertTrue(e.getMessage().contains("nonExistent"));
        }
    }
}
