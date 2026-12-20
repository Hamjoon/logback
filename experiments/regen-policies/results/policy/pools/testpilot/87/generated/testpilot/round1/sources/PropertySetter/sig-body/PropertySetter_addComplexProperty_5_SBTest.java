package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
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
        Context mockContext = Mockito.mock(Context.class);
        PropertySetter setter = new PropertySetter(bean, mockContext);

        // Act: invoke the complex‑property addition.
        setter.addComplexProperty("Foo", "expectedValue");

        // Assert: the bean's addFoo method must have been called with the supplied value.
        assertEquals("The addFoo method should have been invoked with the given argument",
                "expectedValue", bean.getFooValue());
    }
}
