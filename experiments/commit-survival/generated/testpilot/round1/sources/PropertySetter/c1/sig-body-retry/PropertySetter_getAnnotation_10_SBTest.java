package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class PropertySetter_getAnnotation_10_SBTest {

    // -------------------------------------------------------------------------
    // Helper annotation and bean used for the test
    // -------------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    private @interface MyAnno {
        String value() default "default";
    }

    private static class TestBean {
        @MyAnno("testValue")
        public void annotatedMethod() {
            // no‑op
        }

        public void nonAnnotatedMethod() {
            // no‑op
        }
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------
    @Test
    public void testGetAnnotation() throws Exception {
        // Arrange – create a PropertySetter for any target object.
        // The current Logback version requires a BeanDescriptionCache instance.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new Object());

        // Obtain the Method objects we will pass to getAnnotation
        Method annotated = TestBean.class.getMethod("annotatedMethod");
        Method nonAnnotated = TestBean.class.getMethod("nonAnnotatedMethod");

        // Act – call getAnnotation with a non‑null method that carries the annotation
        MyAnno annoFromAnnotated = setter.getAnnotation("ignored", MyAnno.class, annotated);
        // Act – call getAnnotation with a non‑null method that does NOT carry the annotation
        MyAnno annoFromNonAnnotated = setter.getAnnotation("ignored", MyAnno.class, nonAnnotated);
        // Act – call getAnnotation with a null method reference
        MyAnno annoFromNull = setter.getAnnotation("ignored", MyAnno.class, null);

        // Assert – the annotated method yields the expected annotation instance
        assertNotNull("Annotation should be retrieved from annotated method", annoFromAnnotated);
        assertEquals("testValue", annoFromAnnotated.value());

        // Assert – a method without the annotation yields null
        assertNull("Annotation should be null for method without the annotation", annoFromNonAnnotated);

        // Assert – a null Method argument yields null
        assertNull("Annotation should be null when the Method argument is null", annoFromNull);
    }
}
