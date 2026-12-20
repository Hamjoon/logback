package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getSetter(String)}.
 */
public class BeanDescription_getSetter_5_SBTest {

    // Simple bean used for testing
    public static class TestBean {
        private String foo;
        private int bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // getters are irrelevant for this test
        public String getFoo() { return foo; }
        public int getBar() { return bar; }
    }

    @Test
    public void testGetSetter() throws Exception {
        // BeanDescription requires the bean class plus three maps (getters, setters, property descriptors).
        // For this test we only need the class; the maps can be empty because the
        // BeanDescription implementation will lazily populate them.
        Map<String, Method> emptyGetters = new HashMap<>();
        Map<String, Method> emptySetters = new HashMap<>();
        Map<String, Method> emptyDescriptors = new HashMap<>();

        // Create a BeanDescription for the test bean
        BeanDescription bd = new BeanDescription(TestBean.class,
                                                  emptyGetters,
                                                  emptySetters,
                                                  emptyDescriptors);

        // Retrieve the setter for property "foo"
        Method setterFoo = bd.getSetter("foo");
        assertNotNull("Setter for property 'foo' should not be null", setterFoo);
        // Verify that the returned method is the expected one
        Method expectedFoo = TestBean.class.getMethod("setFoo", String.class);
        assertSame("Returned setter should be the exact Method object from the class", expectedFoo, setterFoo);

        // Retrieve the setter for property "bar"
        Method setterBar = bd.getSetter("bar");
        assertNotNull("Setter for property 'bar' should not be null", setterBar);
        Method expectedBar = TestBean.class.getMethod("setBar", int.class);
        assertSame("Returned setter should be the exact Method object from the class", expectedBar, setterBar);

        // Request a setter for a non‑existent property
        assertNull("Setter for an unknown property should be null", bd.getSetter("baz"));
    }
}
