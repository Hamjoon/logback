package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultClass;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getDefaultClassNameByAnnonation_11_SBTest {

    // Simple bean with one method annotated with @DefaultClass and one without.
    public static class DummyBean {
        @DefaultClass(String.class)
        public void setAnnotated(String value) {
            // no‑op
        }

        public void setNotAnnotated(String value) {
            // no‑op
        }
    }

    @Test
    public void testGetDefaultClassNameByAnnonation() throws Exception {
        // PropertySetter now requires a BeanDescriptionCache instance as first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new Object());

        // Method that carries the @DefaultClass annotation.
        Method annotatedMethod = DummyBean.class.getMethod("setAnnotated", String.class);
        // Method that does NOT carry the annotation.
        Method nonAnnotatedMethod = DummyBean.class.getMethod("setNotAnnotated", String.class);

        // The method should return the class specified in the annotation.
        Class<?> resultAnnotated = setter.getDefaultClassNameByAnnonation("annotated", annotatedMethod);
        assertEquals("The annotated method should return String.class", String.class, resultAnnotated);

        // The method should return null when the annotation is absent.
        Class<?> resultNonAnnotated = setter.getDefaultClassNameByAnnonation("notAnnotated", nonAnnotatedMethod);
        assertNull("The non‑annotated method should return null", resultNonAnnotated);
    }
}
