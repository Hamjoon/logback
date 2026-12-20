package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

/**
 * Tests for {@link PropertySetter#invokeMethodWithSingleParameterOnThisObject(Method, Object)}.
 */
public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_5_STest {

    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // --------------------------------------------------------------------
        // A simple bean with a single‑argument setter that we will manipulate.
        // --------------------------------------------------------------------
        class TestBean {
            private String value;

            public void setValue(String v) {
                this.value = v;
            }

            public String getValue() {
                return value;
            }
        }

        // --------------------------------------------------------------------
        // Prepare the PropertySetter instance and obtain the target method.
        // --------------------------------------------------------------------
        TestBean bean = new TestBean();
        // PropertySetter now requires a BeanDescriptionCache instance as the first argument.
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);
        Method targetMethod = TestBean.class.getMethod("setValue", String.class);

        // --------------------------------------------------------------------
        // Access the non‑public method we want to test via reflection.
        // --------------------------------------------------------------------
        Method invokeMethod = PropertySetter.class.getDeclaredMethod(
                "invokeMethodWithSingleParameterOnThisObject",
                Method.class,
                Object.class);
        invokeMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 1) Happy path – the method should be invoked and the bean updated.
        // --------------------------------------------------------------------
        invokeMethod.invoke(setter, targetMethod, "hello");
        assertEquals("hello", bean.getValue());

        // --------------------------------------------------------------------
        // 2) Error path – passing an incompatible argument type should result
        //    in a PropertySetterException wrapped in an InvocationTargetException.
        // --------------------------------------------------------------------
        try {
            invokeMethod.invoke(setter, targetMethod, 123); // int cannot be assigned to String
            fail("Expected PropertySetterException due to type mismatch");
        } catch (InvocationTargetException ite) {
            // The cause of the InvocationTargetException must be a PropertySetterException.
            assertTrue(ite.getCause() instanceof PropertySetterException);
            PropertySetterException pse = (PropertySetterException) ite.getCause();
            assertThat(pse.getMessage(), Matchers.containsString("Could not invoke method"));
        }
    }
}
