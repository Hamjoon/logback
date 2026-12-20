package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObjClass_3_SBTest {

    /**
     * Simple bean used only for the purpose of this test.
     */
    public static class DummyBean {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testGetObjClass() {
        // Arrange: create a bean instance and a PropertySetter for it.
        // PropertySetter now requires a BeanDescriptionCache instance as the first argument.
        DummyBean bean = new DummyBean();
        BeanDescriptionCache cache = BeanDescriptionCache.getInstance();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act: retrieve the class stored inside the PropertySetter.
        Class<?> objClass = setter.getObjClass();

        // Assert: the returned class must be exactly the bean's runtime class.
        assertEquals("PropertySetter should return the bean's class", DummyBean.class, objClass);
    }
}
