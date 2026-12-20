package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_6_STest {

    // Simple bean used for testing
    public static class TestBean {
        private String value;
        private int number;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public void setInt(int number) {
            this.number = number;
        }

        public int getInt() {
            return number;
        }
    }

    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // ----- successful invocation with a reference type -----
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache(); // new constructor requirement
        PropertySetter setter = new PropertySetter(cache, bean);

        Method setValueMethod = TestBean.class.getMethod("setValue", String.class);
        setter.invokeMethodWithSingleParameterOnThisObject(setValueMethod, "hello world");

        assertEquals("hello world", bean.getValue());

        // ----- failure invocation with a primitive type and null argument -----
        Method setIntMethod = TestBean.class.getMethod("setInt", int.class);
        try {
            // Passing null for a primitive int should cause a PropertySetterException
            setter.invokeMethodWithSingleParameterOnThisObject(setIntMethod, null);
            fail("Expected PropertySetterException due to null for primitive parameter");
        } catch (PropertySetterException e) {
            // Expected path – the exception message should indicate the conversion problem
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("cannot convert"));
        }
    }
}
