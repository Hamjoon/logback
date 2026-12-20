package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#setComplexProperty(String, Object)}.
 *
 * The test verifies that a valid setter method is correctly located and invoked,
 * resulting in the target object's property being updated. It also checks that
 * calling the method with a non‑existent property does not throw an exception
 * and leaves the target object unchanged.
 */
public class PropertySetter_setComplexProperty_8_SBTest {

    /** Simple bean used for the test. */
    public static class TestBean {
        private Object complex;
        private Object missing;

        public void setComplex(Object complex) {
            this.complex = complex;
        }

        public Object getComplex() {
            return complex;
        }

        // No setter for "missing" – used to test the warning path.
        public Object getMissing() {
            return missing;
        }
    }

    @Test
    public void testSetComplexProperty() {
        // Arrange: create a bean, a mock BeanDescriptionCache and the PropertySetter under test.
        TestBean bean = new TestBean();
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        PropertySetter setter = new PropertySetter(bean, mockCache);

        // Act 1: set a property that has a proper setter.
        String expectedValue = "complexValue";
        setter.setComplexProperty("complex", expectedValue);

        // Assert 1: the bean's property must have been updated.
        assertEquals("The setter should have been invoked and the value stored.",
                expectedValue, bean.getComplex());

        // Act 2: attempt to set a property that does NOT have a setter.
        // This should be a no‑op and must not throw any exception.
        setter.setComplexProperty("missing", "anyValue");

        // Assert 2: the bean's 'missing' field should remain null.
        assertNull("No setter exists for 'missing', so the field must stay null.",
                bean.getMissing());
    }
}
