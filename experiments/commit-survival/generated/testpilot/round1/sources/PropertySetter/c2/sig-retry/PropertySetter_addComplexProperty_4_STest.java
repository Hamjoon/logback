package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_addComplexProperty_4_STest {

    // Simple bean used as the target of PropertySetter
    public static class Parent {
        private Child child;

        public void setChild(Child child) {
            this.child = child;
        }

        public Child getChild() {
            return child;
        }
    }

    // Simple bean used as the complex property to be added
    public static class Child {
        private final String name;

        public Child() {
            this.name = "default";
        }

        public Child(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testAddComplexProperty() throws PropertySetterException {
        // Arrange: create parent and child instances
        Parent parent = new Parent();
        Child child = new Child("test-child");

        // Act: use PropertySetter to add the complex property
        BeanDescriptionCache cache = new BeanDescriptionCache(); // required by the current constructor
        PropertySetter setter = new PropertySetter(cache, parent);
        setter.addComplexProperty("child", child);

        // Assert: the child's reference should be stored in the parent via the setter
        assertSame("The child instance should be set on the parent", child, parent.getChild());
        assertEquals("The child's name should be preserved", "test-child", parent.getChild().getName());
    }
}
