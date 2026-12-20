package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test that {@link BeanDescription#getSetter(String)} correctly resolves
 * setter methods for a simple bean.
 *
 * The original test failed because {@link BeanDescription} does not expose a
 * public constructor that takes only a {@code Class}.  The proper way to obtain
 * a {@code BeanDescription} instance is via the static factory method
 * {@code getBeanDescription(Class)} which builds the internal maps required by
 * the constructor.
 */
public class BeanDescription_getSetter_5_SBTest {

    // Simple bean with a couple of setters for testing
    public static class TestBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Non‑setter method to ensure it is not mistakenly returned
        public String getFoo() {
            return foo;
        }
    }

    @Test
    public void testGetSetter() throws Exception {
        // Obtain a BeanDescription for the TestBean class using the public factory method
        BeanDescription beanDescription = BeanDescription.getBeanDescription(TestBean.class);

        // Verify that the setter for property "foo" is correctly resolved
        Method fooSetter = beanDescription.getSetter("foo");
        Method expectedFooSetter = TestBean.class.getMethod("setFoo", String.class);
        assertNotNull("Setter for property 'foo' should not be null", fooSetter);
        assertEquals("Setter for property 'foo' should be setFoo(String)", expectedFooSetter, fooSetter);

        // Verify that the setter for property "bar" is correctly resolved
        Method barSetter = beanDescription.getSetter("bar");
        Method expectedBarSetter = TestBean.class.getMethod("setBar", int.class);
        assertNotNull("Setter for property 'bar' should not be null", barSetter);
        assertEquals("Setter for property 'bar' should be setBar(int)", expectedBarSetter, barSetter);

        // Verify that a non‑existent property returns null
        assertNull("Setter for unknown property should be null", beanDescription.getSetter("baz"));
    }
}
