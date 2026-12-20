package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertySetter#getObjClass()}.
 */
public class PropertySetter_getObjClass_3_STest {

    // Simple bean used for the first part of the test
    public static class MyBean {
        private String name;
        public void setName(String name) { this.name = name; }
        public String getName() { return name; }
    }

    @Test
    public void testGetObjClass() {
        // -----------------------------------------------------------------
        // 1. Normal object – the returned class should be the concrete class
        // -----------------------------------------------------------------
        MyBean bean = new MyBean();
        PropertySetter setterForBean = new PropertySetter(bean);
        assertEquals("The class returned for a regular bean should be its concrete type",
                MyBean.class, setterForBean.getObjClass());

        // -----------------------------------------------------------------
        // 2. DefaultClass wrapper – the returned class should be the class
        //    supplied by the DefaultClass implementation
        // -----------------------------------------------------------------
        // Create an anonymous DefaultClass that pretends to represent java.lang.String
        DefaultClass defaultClass = new DefaultClass() {
            @Override
            public Class<?> getTheClass() {
                return String.class;
            }
        };

        // PropertySetter can be constructed with a DefaultClass instance
        PropertySetter setterForDefault = new PropertySetter(defaultClass);
        assertEquals("When the wrapped object is a DefaultClass, getObjClass() must return the class supplied by it",
                String.class, setterForDefault.getObjClass());
    }
}
