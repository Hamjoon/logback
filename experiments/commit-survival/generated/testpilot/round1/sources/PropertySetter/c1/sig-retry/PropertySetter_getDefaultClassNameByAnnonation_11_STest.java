package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getDefaultClassNameByAnnonation_11_STest {

    // Dummy nested component used for the @DefaultClass annotation
    public static class MyChild {
    }

    // Bean with a setter method annotated with @DefaultClass and another without it
    public static class DummyBean {
        @DefaultClass(MyChild.class)
        public void setChild(Object child) {
            // no‑op
        }

        public void setOther(Object other) {
            // no‑op
        }
    }

    @Test
    public void testGetDefaultClassNameByAnnonation() throws Exception {
        // Arrange: create a PropertySetter for the dummy bean
        Context context = new ContextBase();                     // provide a Context instance
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        PropertySetter setter = new PropertySetter(new DummyBean(), cache);

        // Act & Assert: method annotated with @DefaultClass should return the annotated class
        Method annotatedMethod = DummyBean.class.getMethod("setChild", Object.class);
        Class<?> annotatedResult = setter.getDefaultClassNameByAnnonation("child", annotatedMethod);
        assertEquals("The method should return the class specified by @DefaultClass",
                MyChild.class, annotatedResult);

        // Act & Assert: method without @DefaultClass should return null
        Method nonAnnotatedMethod = DummyBean.class.getMethod("setOther", Object.class);
        Class<?> nonAnnotatedResult = setter.getDefaultClassNameByAnnonation("other", nonAnnotatedMethod);
        assertNull("A method without @DefaultClass should yield null", nonAnnotatedResult);
    }
}
