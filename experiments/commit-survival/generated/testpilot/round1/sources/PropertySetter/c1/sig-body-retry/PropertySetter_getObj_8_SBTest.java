package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertySetter_getObj_8_SBTest {

    /**
     * Simple bean used as the target object for PropertySetter.
     */
    public static class TestBean {
        private String value;

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    @Test
    public void testGetObj() throws Exception {
        // Arrange: create a bean instance and a PropertySetter for it
        TestBean bean = new TestBean();

        // PropertySetter now requires a BeanDescriptionCache as the first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);

        // Act: retrieve the object stored inside the PropertySetter
        Object result = setter.getObj();

        // Assert: the returned object must be the exact same instance we passed in
        assertSame("PropertySetter#getObj() should return the original object", bean, result);
    }
}
