package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#addComplexProperty(String, Object)}.
 */
public class PropertySetter_addComplexProperty_5_SBTest {

    /**
     * Simple bean that provides an {@code addFoo} method.
     */
    public static class TestBean {
        private String fooValue;

        public void addFoo(String value) {
            this.fooValue = value;
        }

        public String getFooValue() {
            return fooValue;
        }
    }

    @Test
    public void testAddComplexProperty() throws PropertySetterException {
        // Arrange: create a bean and a PropertySetter for it.
        TestBean bean = new TestBean();

        // PropertySetter now expects a BeanDescriptionCache, not a Context.
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        PropertySetter setter = new PropertySetter(bean, mockCache);

        // Act: invoke the complex‑property addition.
        setter.addComplexProperty("Foo", "expectedValue");

        // Assert: the bean's addFoo method must have been called with the supplied value.
        assertEquals(
                "The addFoo method should have been invoked with the given argument",
                "expectedValue",
                bean.getFooValue()
        );
    }
}
