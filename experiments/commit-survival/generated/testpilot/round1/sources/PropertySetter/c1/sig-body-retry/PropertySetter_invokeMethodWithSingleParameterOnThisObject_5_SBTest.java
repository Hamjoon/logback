package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.matches;

/**
 * Tests the package‑private method
 * {@code PropertySetter.invokeMethodWithSingleParameterOnThisObject(Method, Object)}.
 *
 * The test covers:
 * <ul>
 *   <li>Successful invocation of a target method with a single argument.</li>
 *   <li>Proper error handling when the target method throws an exception
 *       (the {@code addError(String, Throwable)} method of {@link
 *       ch.qos.logback.core.spi.ContextAwareBase} must be called).</li>
 * </ul>
 */
public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_5_SBTest {

    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful invocation
        // -----------------------------------------------------------------
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache instance
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // the method we want to invoke on the bean
        Method beanSetterMethod = TestBean.class.getMethod("setValue", String.class);

        // the private helper method inside PropertySetter
        Method invokeMethod = PropertySetter.class
                .getDeclaredMethod("invokeMethodWithSingleParameterOnThisObject", Method.class, Object.class);
        invokeMethod.setAccessible(true);

        // invoke the helper – it should call bean.setValue("hello")
        invokeMethod.invoke(setter, beanSetterMethod, "hello");

        // verify the bean state
        assertEquals("hello", bean.getValue());

        // -----------------------------------------------------------------
        // 2. Invocation that throws an exception – verify error handling
        // -----------------------------------------------------------------
        // spy the setter so we can verify the call to addError(...)
        PropertySetter spySetter = Mockito.spy(new PropertySetter(cache, bean));

        // method that deliberately throws an exception
        Method beanErrorMethod = TestBean.class.getMethod("setValueThrows", String.class);

        // invoke the helper on the spy – the underlying bean method will throw
        invokeMethod.invoke(spySetter, beanErrorMethod, "bad");

        // verify that addError(String, Throwable) was called with a message that
        // contains the method name and the parameter type
        Mockito.verify(spySetter).addError(
                matches("Could not invoke method setValueThrows in class .* with parameter of type java\\.lang\\.String"),
                any(Throwable.class));
    }

    /**
     * Simple bean used for the test. It provides a normal setter and a setter
     * that throws an exception to trigger the error handling path.
     */
    public static class TestBean {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }

        public void setValueThrows(String v) {
            throw new IllegalArgumentException("forced exception");
        }
    }
}
