package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_6_STest {

    // Simple bean used for the test
    public static class TestBean {
        private String value;
        private Integer number;

        public void setValue(String value) {
            this.value = value;
        }

        public void setNumber(Integer number) {
            this.number = number;
        }

        public String getValue() {
            return value;
        }

        public Integer getNumber() {
            return number;
        }
    }

    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // Arrange: create bean and PropertySetter
        TestBean bean = new TestBean();
        // PropertySetter now requires a BeanDescriptionCache instance as first argument
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        // Act 1: invoke setValue(String) with a non‑null argument
        Method setValueMethod = TestBean.class.getMethod("setValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(setValueMethod, "hello");

        // Assert 1: the bean's value should be set
        assertEquals("hello", bean.getValue());

        // Act 2: invoke setNumber(Integer) with a null argument
        Method setNumberMethod = TestBean.class.getMethod("setNumber", Integer.class);
        setter.invokeMethodWithSingleParameterOnThisObject(setNumberMethod, null);

        // Assert 2: the bean's number should be null (no exception should be thrown)
        assertNull(bean.getNumber());

        // Act 3: invoke setNumber(Integer) with a compatible primitive wrapper
        setter.invokeMethodWithSingleParameterOnThisObject(setNumberMethod, Integer.valueOf(42));

        // Assert 3: the bean's number should be updated
        assertEquals(Integer.valueOf(42), bean.getNumber());

        // Verify that invoking with an incompatible type throws PropertySetterException
        try {
            setter.invokeMethodWithSingleParameterOnThisObject(setNumberMethod, "not-a-number");
            fail("Expected PropertySetterException due to type mismatch");
        } catch (PropertySetterException e) {
            // Expected path
            assertTrue(e.getMessage().contains("cannot convert"));
        }
    }
}
