package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertySetter#setComplexProperty(String, Object)}.
 */
public class PropertySetter_setComplexProperty_8_STest {

    // Simple bean used for the test
    public static class Parent {
        private Child child;

        public void setChild(Child child) {
            this.child = child;
        }

        public Child getChild() {
            return child;
        }
    }

    // Another simple bean that will be set as a complex property
    public static class Child {
        // no fields needed for this test
    }

    @Test
    public void testSetComplexProperty() {
        // ----- successful setting of a known complex property -----
        Parent parent = new Parent();

        // PropertySetter now expects a BeanDescriptionCache instead of a Context
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(parent, cache);

        Child childInstance = new Child();
        // this should invoke Parent#setChild(Child)
        setter.setComplexProperty("child", childInstance);

        // verify that the child was correctly injected
        assertSame("The child instance should be set on the parent", childInstance, parent.getChild());

        // ----- attempt to set an unknown complex property -----
        try {
            setter.setComplexProperty("nonExistentProperty", new Object());
            fail("Expected PropertySetterException because the property does not exist");
        } catch (PropertySetterException e) {
            // The exception message should contain the offending property name
            assertThat(e.getMessage(), Matchers.containsString("nonExistentProperty"));
        }
    }
}
