package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToSetter()}.
 */
public class BeanDescription_getPropertyNameToSetter_3_STest {

    // A simple bean used only for this test.
    public static class TestBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Not a setter – should be ignored.
        public void doSomething() { }
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // Arrange: create a BeanDescription for the test bean.
        BeanDescription beanDescription = new BeanDescription(TestBean.class);

        // Act: retrieve the property‑name‑to‑setter map.
        Map<String, Method> propertyToSetter = beanDescription.getPropertyNameToSetter();

        // Assert: the map contains exactly the two expected entries.
        assertNotNull("Map must not be null", propertyToSetter);
        assertEquals("Map should contain exactly two entries", 2, propertyToSetter.size());

        // Verify the 'foo' property.
        Method expectedFooSetter = TestBean.class.getMethod("setFoo", String.class);
        assertTrue("Map should contain key 'foo'", propertyToSetter.containsKey("foo"));
        assertEquals("Setter for 'foo' should be setFoo(String)", expectedFooSetter,
                propertyToSetter.get("foo"));

        // Verify the 'bar' property.
        Method expectedBarSetter = TestBean.class.getMethod("setBar", int.class);
        assertTrue("Map should contain key 'bar'", propertyToSetter.containsKey("bar"));
        assertEquals("Setter for 'bar' should be setBar(int)", expectedBarSetter,
                propertyToSetter.get("bar"));

        // Ensure non‑setter methods are not present.
        assertFalse("Map should not contain a key for non‑setter method", propertyToSetter.containsKey("doSomething"));
    }
}
