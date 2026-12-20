package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObjClass_4_SBTest {

    // Simple bean used for the test
    public static class DummyBean {
        private String name;
        public void setName(String name) {
            this.name = name;
        }
        public String getName() {
            return name;
        }
    }

    @Test
    public void testGetObjClass() {
        DummyBean bean = new DummyBean();
        PropertySetter setter = new PropertySetter(bean);
        assertEquals("The objClass should be the runtime class of the bean",
                     DummyBean.class, setter.getObjClass());
    }
}
