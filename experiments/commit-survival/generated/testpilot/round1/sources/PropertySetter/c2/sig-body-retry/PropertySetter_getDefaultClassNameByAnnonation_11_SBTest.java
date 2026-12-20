package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescription;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getDefaultClassNameByAnnonation_11_SBTest {

    // Dummy classes used for the test
    static class ExampleDefault {
        // empty – just a marker class
    }

    static class Dummy {
        @DefaultClass(ExampleDefault.class)
        public void setFoo(String value) {
            // no‑op
        }

        public void setBar(String value) {
            // no‑op
        }
    }

    @Test
    public void testGetDefaultClassNameByAnnonation() throws Exception {
        // Prepare a PropertySetter instance for the dummy target
        Dummy dummy = new Dummy();

        // BeanDescriptionCache is not static in this version, so we need an instance
        BeanDescriptionCache cache = new BeanDescriptionCache();
        BeanDescription beanDescription = cache.getBeanDescription(Dummy.class);

        PropertySetter setter = new PropertySetter(dummy, beanDescription);

        // 1. Method that carries @DefaultClass – should return the annotated class
        Method annotatedMethod = Dummy.class.getMethod("setFoo", String.class);
        Class<?> defaultClass = setter.getDefaultClassNameByAnnonation("foo", annotatedMethod);
        assertEquals("The method is annotated with @DefaultClass(ExampleDefault.class)",
                ExampleDefault.class, defaultClass);

        // 2. Method without @DefaultClass – should return null
        Method nonAnnotatedMethod = Dummy.class.getMethod("setBar", String.class);
        Class<?> noDefaultClass = setter.getDefaultClassNameByAnnonation("bar", nonAnnotatedMethod);
        assertNull("Method without @DefaultClass should yield null", noDefaultClass);
    }
}
