package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObjClass_3_SBTest {

    /**
     * Simple bean used only for the purpose of this test.
     */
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
        // Arrange: create a bean instance and a PropertySetter for it
        TestBean bean = new TestBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act: retrieve the class stored inside the PropertySetter
        Class<?> objClass = setter.getObjClass();

        // Assert: the returned class must be exactly the bean's runtime class
        assertEquals("PropertySetter should return the bean's class", TestBean.class, objClass);
    }
}
