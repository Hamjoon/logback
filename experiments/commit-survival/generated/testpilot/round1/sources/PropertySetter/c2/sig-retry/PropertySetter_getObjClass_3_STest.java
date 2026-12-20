package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultClass;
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
        BeanDescriptionCache cache = new BeanDescriptionCache();
        MyBean bean = new MyBean();
        PropertySetter setterForBean = new PropertySetter(cache, bean);
        assertEquals("The class returned for a regular bean should be its concrete type",
                MyBean.class, setterForBean.getObjClass());

        // -----------------------------------------------------------------
        // 2. DefaultClass wrapper – the returned class should be the class
        //    supplied by the DefaultClass implementation
        // -----------------------------------------------------------------
        // Create a mock DefaultClass that pretends to represent java.lang.String
        DefaultClass defaultClass = Mockito.mock(DefaultClass.class);
        Mockito.when(defaultClass.value()).thenReturn(String.class);

        // PropertySetter can be constructed with a DefaultClass instance
        PropertySetter setterForDefault = new PropertySetter(cache, defaultClass);
        assertEquals("When the wrapped object is a DefaultClass, getObjClass() must return the class supplied by it",
                String.class, setterForDefault.getObjClass());
    }
}
