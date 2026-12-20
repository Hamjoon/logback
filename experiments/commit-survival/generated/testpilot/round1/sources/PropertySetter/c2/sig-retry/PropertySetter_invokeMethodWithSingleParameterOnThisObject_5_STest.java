package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_invokeMethodWithSingleParameterOnThisObject_5_STest {

    // Simple bean with a normal setter
    public static class TestBean {
        private String value;

        public void setValue(String v) {
            this.value = v;
        }

        public String getValue() {
            return value;
        }
    }

    // Bean whose setter always throws an exception
    public static class TestBeanException {
        public void setBad(String v) {
            throw new IllegalArgumentException("bad value");
        }
    }

    @Test
    public void testInvokeMethodWithSingleParameterOnThisObject() throws Exception {
        // --------------------------------------------------------------------
        // 1. Successful invocation
        // --------------------------------------------------------------------
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache instance plus the target object
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        Method targetMethod = TestBean.class.getMethod("setValue", String.class);

        // Access the package‑private method we want to test
        Method invokeMethod = PropertySetter.class
                .getDeclaredMethod("invokeMethodWithSingleParameterOnThisObject",
                        Method.class, Object.class);
        invokeMethod.setAccessible(true);

        // invoke the method via reflection
        invokeMethod.invoke(setter, targetMethod, "expected");

        // verify that the bean's state was changed
        assertEquals("expected", bean.getValue());

        // --------------------------------------------------------------------
        // 2. Invocation that should result in a PropertySetterException
        // --------------------------------------------------------------------
        TestBeanException beanEx = new TestBeanException();
        PropertySetter setterEx = new PropertySetter(cache, beanEx);
        Method badMethod = TestBeanException.class.getMethod("setBad", String.class);

        try {
            invokeMethod.invoke(setterEx, badMethod, "any");
            fail("Expected PropertySetterException to be thrown");
        } catch (InvocationTargetException ite) {
            // The reflective call wraps the actual exception in InvocationTargetException
            Throwable cause = ite.getCause();
            assertTrue("Cause should be PropertySetterException", cause instanceof PropertySetterException);
            // Verify that the original exception is preserved as the root cause
            assertTrue(cause.getCause() instanceof IllegalArgumentException);
            assertEquals("bad value", cause.getCause().getMessage());
        }
    }
}
