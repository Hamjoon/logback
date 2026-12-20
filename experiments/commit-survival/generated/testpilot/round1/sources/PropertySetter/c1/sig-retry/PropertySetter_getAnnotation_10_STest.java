package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getAnnotation_10_STest {

    // -------------------------------------------------------------------------
    // Test annotation and bean used for the test
    // -------------------------------------------------------------------------

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface MyAnnotation {
        String value();
    }

    public static class TestBean {
        @MyAnnotation("expectedValue")
        public void setFoo(String foo) {
            // no‑op
        }
    }

    // -------------------------------------------------------------------------
    // The single test method
    // -------------------------------------------------------------------------

    @Test
    public void testGetAnnotation() throws Exception {
        // obtain the method that carries the annotation
        Method method = TestBean.class.getMethod("setFoo", String.class);

        // create a PropertySetter instance – it needs a target object and a cache.
        // BeanDescriptionCache requires a Context, so we provide a ContextBase.
        BeanDescriptionCache cache = new BeanDescriptionCache(new ContextBase());
        PropertySetter setter = new PropertySetter(new TestBean(), cache);

        // invoke the method under test
        MyAnnotation annotation = setter.getAnnotation("foo", MyAnnotation.class, method);

        // verify that the annotation is correctly retrieved
        assertNotNull("Annotation should not be null", annotation);
        assertEquals("Annotation value should match the declared one",
                "expectedValue", annotation.value());
    }
}
