package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import org.junit.Test;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.annotation.ElementType;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getAnnotation_10_STest {

    // Simple runtime annotation used for the test
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.METHOD, ElementType.FIELD})
    public @interface MyAnnotation {
        String value();
    }

    // Bean with an annotated setter method
    public static class TestBean {
        private String foo;

        @MyAnnotation("test-value")
        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    @Test
    public void testGetAnnotation() throws Exception {
        // Arrange: create bean and PropertySetter instance
        TestBean bean = new TestBean();
        // The current PropertySetter constructor requires a BeanDescriptionCache instance
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        // Obtain the annotated setter method via reflection
        Method setterMethod = TestBean.class.getMethod("setFoo", String.class);

        // Act: retrieve the annotation using PropertySetter#getAnnotation
        MyAnnotation annotation = setter.getAnnotation("foo", MyAnnotation.class, setterMethod);

        // Assert: annotation should be present and contain the expected value
        assertNotNull("Annotation should be found on the setter method", annotation);
        assertEquals("test-value", annotation.value());

        // Additional check: when no annotation is present (different property name), result should be null
        MyAnnotation missing = setter.getAnnotation("bar", MyAnnotation.class, null);
        assertNull("No annotation should be returned for a non‑existent property", missing);
    }
}
