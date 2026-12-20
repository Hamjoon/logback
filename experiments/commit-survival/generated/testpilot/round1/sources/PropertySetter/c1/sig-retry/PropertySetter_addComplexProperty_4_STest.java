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

/**
 * Tests for {@link PropertySetter#addComplexProperty(String, Object)}.
 */
public class PropertySetter_addComplexProperty_4_STest {

    /**
     * Simple bean used for the test. It exposes a collection‑style
     * {@code addValue} method that {@code PropertySetter} should discover
     * via reflection when {@code addComplexProperty("value", …)} is called.
     */
    public static class TestBean {
        private final java.util.List<String> values = new java.util.ArrayList<>();

        public void addValue(String v) {
            values.add(v);
        }

        public java.util.List<String> getValues() {
            return values;
        }
    }

    @Test
    public void testAddComplexProperty() throws Exception {
        // Arrange – a bean with an add‑style method and a fresh PropertySetter.
        TestBean bean = new TestBean();
        // The current PropertySetter constructor requires a BeanDescriptionCache.
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        // Act – add two complex properties.
        setter.addComplexProperty("value", "first");
        setter.addComplexProperty("value", "second");

        // Assert – the bean's collection contains the added values in order.
        assertEquals("Two values should have been added", 2, bean.getValues().size());
        assertThat(bean.getValues(), Matchers.contains("first", "second"));

        // Act & Assert – trying to add a property for which no add‑method exists
        // must result in a PropertySetterException.
        try {
            setter.addComplexProperty("nonexistent", "oops");
            fail("Expected PropertySetterException for unknown property name");
        } catch (PropertySetterException expected) {
            // expected path – verify the message mentions the missing property.
            assertThat(expected.getMessage(), Matchers.containsString("nonexistent"));
        }
    }
}
