package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getAnnotation_10_SBTest {

    // -------------------------------------------------------------------------
    // Helper annotation and bean used for the test
    // -------------------------------------------------------------------------
    @Retention(RetentionPolicy.RUNTIME)
    public @interface MyAnnotation {
        String value();
    }

    public static class DummyBean {
        @MyAnnotation("test-value")
        public void annotatedMethod() {
            // no-op
        }

        public void nonAnnotatedMethod() {
            // no-op
        }
    }

    /**
     * Subclass of {@link PropertySetter} that exposes the protected
     * {@code getAnnotation} method for testing purposes.
     */
    private static class TestablePropertySetter extends PropertySetter {
        public TestablePropertySetter(Object o) {
            // PropertySetter now requires a BeanDescriptionCache instance.
            super(new BeanDescriptionCache(), o);
        }

        public <T extends Annotation> T invokeGetAnnotation(String name,
                                                            Class<T> annotationClass,
                                                            Method relevantMethod) {
            return super.getAnnotation(name, annotationClass, relevantMethod);
        }
    }

    @Test
    public void testGetAnnotation() throws Exception {
        // Arrange
        DummyBean bean = new DummyBean();
        TestablePropertySetter setter = new TestablePropertySetter(bean);

        Method annotated = DummyBean.class.getMethod("annotatedMethod");
        Method nonAnnotated = DummyBean.class.getMethod("nonAnnotatedMethod");

        // Act & Assert
        // 1. When a method with the annotation is supplied, the annotation should be returned.
        MyAnnotation ann = setter.invokeGetAnnotation("anyName", MyAnnotation.class, annotated);
        assertNotNull("Annotation should be retrieved from the method", ann);
        assertEquals("test-value", ann.value());

        // 2. When a method without the annotation is supplied, null should be returned.
        MyAnnotation missing = setter.invokeGetAnnotation("anyName", MyAnnotation.class, nonAnnotated);
        assertNull("No annotation present on the method, should return null", missing);

        // 3. When the method argument itself is null, the result must be null.
        MyAnnotation nullMethod = setter.invokeGetAnnotation("anyName", MyAnnotation.class, null);
        assertNull("Null method argument should lead to null result", nullMethod);
    }
}
