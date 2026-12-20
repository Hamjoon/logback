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

/**
 * Tests for {@link PropertySetter#setComplexProperty(String, Object)}.
 */
public class PropertySetter_setComplexProperty_7_SBTest {

    /** Simple bean with a writable property. */
    public static class TestBean {
        private Object value;

        public void setValue(Object value) {
            this.value = value;
        }

        public Object getValue() {
            return value;
        }
    }

    @Test
    public void testSetComplexProperty() {
        // -----------------------------------------------------------------
        // 1. Happy path – a matching setter exists and the value is stored.
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(); // <-- provide required cache
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setComplexProperty("value", "hello");

        assertEquals("The bean's setter should have been invoked", "hello", bean.getValue());

        // -----------------------------------------------------------------
        // 2. Unhappy path – no matching setter, a warning should be emitted.
        // -----------------------------------------------------------------
        Object targetWithoutSetter = new Object(); // plain Object has no setFoo(...)
        PropertySetter warningSetter = Mockito.spy(new PropertySetter(cache, targetWithoutSetter));

        warningSetter.setComplexProperty("nonexistent", "ignored");

        // Verify that addWarn was called with a message containing the property name.
        Mockito.verify(warningSetter, Mockito.times(1))
               .addWarn(Mockito.argThat(msg -> msg != null && msg.contains("nonexistent")));
    }
}
