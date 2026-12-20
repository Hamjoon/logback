package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class BeanDescription_getSetter_5_SBTest {

    // Simple bean used for the test
    public static class SampleBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Not a setter (different signature) – should be ignored
        public void setBaz(String baz, int extra) { }
    }

    @Test
    public void testGetSetter() {
        // Create a BeanDescription for the SampleBean class
        BeanDescription beanDescription = new BeanDescription(SampleBean.class);

        // Verify that a valid setter is returned for property "foo"
        Method fooSetter = beanDescription.getSetter("foo");
        assertNotNull("Setter for property 'foo' should not be null", fooSetter);
        assertEquals("setFoo", fooSetter.getName());
        assertArrayEquals(new Class<?>[]{String.class}, fooSetter.getParameterTypes());

        // Verify that a valid setter is returned for property "bar"
        Method barSetter = beanDescription.getSetter("bar");
        assertNotNull("Setter for property 'bar' should not be null", barSetter);
        assertEquals("setBar", barSetter.getName());
        assertArrayEquals(new Class<?>[]{int.class}, barSetter.getParameterTypes());

        // Verify that a non‑existent property returns null
        assertNull("Getter for unknown property should be null", beanDescription.getSetter("unknown"));

        // Verify that a method with an unsupported signature is not considered a setter
        assertNull("Method with wrong signature should not be returned as a setter", beanDescription.getSetter("baz"));
    }
}
