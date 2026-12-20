package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObjClass_3_STest {

    // Simple bean used for testing
    public static class TestBean {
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
        // 1. Direct bean instance – the returned class should be the bean's concrete class.
        TestBean bean = new TestBean();
        PropertySetter setterFromBean = new PropertySetter(bean, new BeanDescriptionCache());
        assertEquals("PropertySetter should return the bean's concrete class",
                TestBean.class, setterFromBean.getObjClass());

        // 2. DefaultClass wrapper – the returned class should be the class wrapped by DefaultClass.
        DefaultClass defaultClass = new DefaultClass(TestBean.class);
        PropertySetter setterFromDefault = new PropertySetter(defaultClass, new BeanDescriptionCache());
        assertEquals("PropertySetter should unwrap DefaultClass and return the wrapped class",
                TestBean.class, setterFromDefault.getObjClass());
    }
}
