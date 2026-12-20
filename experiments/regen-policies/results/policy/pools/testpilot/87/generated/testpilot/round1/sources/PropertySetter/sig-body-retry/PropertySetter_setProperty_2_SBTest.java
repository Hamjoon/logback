package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.util.StringUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_2_SBTest {

    /** Simple bean used for the test. */
    public static class TestBean {
        private String foo;
        private String bar;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }

        // No setter for "baz" – used to trigger a warning.
        public void setBar(String bar) {
            this.bar = bar;
        }

        public String getBar() {
            return bar;
        }
    }

    @Test
    public void testSetProperty() {
        // -----------------------------------------------------------------
        // 1. Normal property setting – the setter exists and the value is
        //    non‑null.
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);
        setter.setProperty("foo", "hello");
        assertEquals("hello", bean.getFoo());

        // -----------------------------------------------------------------
        // 2. Null value – the method should simply return without touching the
        //    bean.
        // -----------------------------------------------------------------
        bean.setFoo("initial");
        setter.setProperty("foo", null);
        assertEquals("initial", bean.getFoo());

        // -----------------------------------------------------------------
        // 3. Unknown property – a warning must be emitted via addWarn().
        //    We use a Mockito spy to verify that the warning is produced.
        // -----------------------------------------------------------------
        PropertySetter spySetter = Mockito.spy(new PropertySetter(new BeanDescriptionCache(), bean));
        spySetter.setProperty("baz", "value"); // "baz" has no setter

        // Verify that addWarn was called with a message containing the property name.
        Mockito.verify(spySetter).addWarn(Mockito.matches("No setter for property \\[baz\\] in .*"));
    }
}
