package ch.qos.logback.core.joran.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObjClass_4_STest {

    // Simple bean used for testing
    public static class SampleBean {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    // Subclass of SampleBean to verify that the exact runtime class is returned
    public static class SubBean extends SampleBean {
        private int id;
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
    }

    @Test
    public void testGetObjClass() {
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // 1. Normal, non‑null object – should return its concrete class
        SampleBean bean = new SampleBean();
        PropertySetter setter = new PropertySetter(cache, bean);
        assertEquals(SampleBean.class, setter.getObjClass());

        // 2. Null object – the contract of PropertySetter#getObjClass() is to return null
        PropertySetter nullSetter = new PropertySetter(cache, null);
        assertNull(nullSetter.getObjClass());

        // 3. Subclass instance – should return the subclass type, not the supertype
        SubBean subBean = new SubBean();
        PropertySetter subSetter = new PropertySetter(cache, subBean);
        assertEquals(SubBean.class, subSetter.getObjClass());
    }
}
