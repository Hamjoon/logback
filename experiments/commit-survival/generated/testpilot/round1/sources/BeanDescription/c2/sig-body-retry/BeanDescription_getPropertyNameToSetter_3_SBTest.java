package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToSetter()}.
 */
public class BeanDescription_getPropertyNameToSetter_3_SBTest {

    // Simple bean used for the test
    public static class SampleBean {
        private String foo;
        private int bar;
        private boolean ignored; // no setter, should not appear

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public void setBar(int bar) {
            this.bar = bar;
        }

        // Non‑standard method – should not be considered a setter
        public void configureBaz(String baz) {
            // no‑op
        }

        // Getter methods (not relevant for this test but present for realism)
        public String getFoo() {
            return foo;
        }

        public int getBar() {
            return bar;
        }
    }

    @Test
    public void testGetPropertyNameToSetter() throws Exception {
        // The BeanDescription constructor in this version of Logback expects
        // the bean class plus three maps (property‑to‑getter, property‑to‑setter,
        // property‑to‑adder).  Passing null for the maps lets the constructor
        // initialise them lazily, which is sufficient for this test.
        BeanDescription beanDesc = new BeanDescription(SampleBean.class, null, null, null);

        // Retrieve the map of property names to setter methods
        Map<String, Method> propToSetter = beanDesc.getPropertyNameToSetter();

        // Verify that the map contains exactly the expected property names
        assertThat(propToSetter.keySet(),
                Matchers.containsInAnyOrder("foo", "bar"));

        // Verify that each entry points to the correct Method instance
        Method fooSetter = SampleBean.class.getMethod("setFoo", String.class);
        Method barSetter = SampleBean.class.getMethod("setBar", int.class);

        assertSame(fooSetter, propToSetter.get("foo"));
        assertSame(barSetter, propToSetter.get("bar"));

        // Ensure that a property without a setter is not present
        assertFalse(propToSetter.containsKey("ignored"));
        // Ensure that a non‑standard method is not mistakenly added
        assertFalse(propToSetter.containsKey("baz"));
    }
}
