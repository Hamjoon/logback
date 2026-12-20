package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_1_SBTest {

    /** Simple bean used for the test. */
    public static class SimpleBean {
        private String foo;
        private int number;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }

        public void setNumber(int number) {
            this.number = number;
        }

        public int getNumber() {
            return number;
        }
    }

    /**
     * A {@link PropertySetter} that records warning messages instead of sending them to a
     * {@link ch.qos.logback.core.spi.ContextAwareBase} implementation.
     */
    public static class TestablePropertySetter extends PropertySetter {
        private final List<String> warnings = new ArrayList<>();

        public TestablePropertySetter(Object obj) {
            // PropertySetter now requires a BeanDescriptionCache instance.
            super(new BeanDescriptionCache(), obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg + " " + ex.getMessage());
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    @Test
    public void testSetProperty() {
        // --------------------------------------------------------------------
        // 1. Normal property setting – the bean should receive the new value.
        // --------------------------------------------------------------------
        SimpleBean bean = new SimpleBean();
        TestablePropertySetter setter = new TestablePropertySetter(bean);

        setter.setProperty("foo", "bar");
        assertEquals("Property 'foo' should be set to 'bar'", "bar", bean.getFoo());
        assertTrue("No warnings expected for a valid property", setter.getWarnings().isEmpty());

        // --------------------------------------------------------------------
        // 2. Null value – the setter must be ignored and no warning emitted.
        // --------------------------------------------------------------------
        setter.setProperty("foo", null);
        // value must stay unchanged
        assertEquals("Value must stay unchanged when null is supplied", "bar", bean.getFoo());
        assertTrue("No warnings expected when value is null", setter.getWarnings().isEmpty());

        // --------------------------------------------------------------------
        // 3. Unknown property – a warning should be recorded.
        // --------------------------------------------------------------------
        setter.setProperty("nonExisting", "value");
        assertThat("A warning about missing setter must be recorded",
                setter.getWarnings(),
                Matchers.hasItem(Matchers.containsString("No setter for property [nonExisting]")));

        // --------------------------------------------------------------------
        // 4. Type conversion error – e.g., setting an int property with a non‑numeric string.
        //    The method catches PropertySetterException and logs a warning.
        // --------------------------------------------------------------------
        setter.setProperty("number", "notANumber");
        assertThat("A warning about failed conversion must be recorded",
                setter.getWarnings(),
                Matchers.hasItem(Matchers.containsString("Failed to set property [number]")));

        // The bean's numeric field must remain at its default value (0).
        assertEquals("Numeric property must stay at default after conversion failure", 0, bean.getNumber());
    }
}
