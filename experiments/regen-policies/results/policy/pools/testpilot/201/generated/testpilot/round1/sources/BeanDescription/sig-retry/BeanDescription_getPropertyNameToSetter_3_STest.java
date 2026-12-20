package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescription
// public Map<String, Method> getPropertyNameToSetter()
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToSetter()}.
 */
public class BeanDescription_getPropertyNameToSetter_3_STest {

    /** Simple bean used for the test. */
    public static class TestBean {
        private String foo;
        private int bar;

        public String getFoo() {
            return foo;
        }

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public int getBar() {
            return bar;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Not a bean property (no setter) – should be ignored.
        public void doSomething() { }
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // Arrange: obtain a BeanDescription for the test bean class.
        // The BeanDescription class provides a static factory method for this purpose.
        BeanDescription beanDescription = BeanDescription.getBeanDescription(TestBean.class);

        // Act: retrieve the map of property names to setter methods.
        Map<String, Method> propertyToSetter = beanDescription.getPropertyNameToSetter();

        // Assert: map is not null and contains exactly the expected entries.
        assertNotNull("The returned map must not be null", propertyToSetter);
        assertThat("Map should contain exactly two entries", propertyToSetter.keySet(),
                containsInAnyOrder("foo", "bar"));

        // Verify that each entry points to the correct Method instance.
        Method expectedFooSetter = TestBean.class.getMethod("setFoo", String.class);
        Method expectedBarSetter = TestBean.class.getMethod("setBar", int.class);

        assertThat(propertyToSetter, hasEntry(equalTo("foo"), sameInstance(expectedFooSetter)));
        assertThat(propertyToSetter, hasEntry(equalTo("bar"), sameInstance(expectedBarSetter)));

        // Ensure that non‑setter methods are not present.
        assertFalse("Non‑setter method should not be present",
                propertyToSetter.containsKey("doSomething"));
    }
}
