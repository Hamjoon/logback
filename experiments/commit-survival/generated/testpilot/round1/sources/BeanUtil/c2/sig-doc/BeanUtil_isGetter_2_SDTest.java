package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_SDTest {

    // Simple bean used only for reflection in the test
    static class SampleBean {
        private String name;
        private boolean active;

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }

        // Not a getter – returns void
        public void getNothing() {
        }

        // Not a getter – has a parameter
        public String getWithParam(String param) {
            return param;
        }

        // Not a getter – does not follow the get/is naming convention
        public String fetchName() {
            return name;
        }
    }

    @Test
    public void testIsGetter() throws Exception {
        Method getName = SampleBean.class.getMethod("getName");
        Method isActive = SampleBean.class.getMethod("isActive");
        Method getNothing = SampleBean.class.getMethod("getNothing");
        Method getWithParam = SampleBean.class.getMethod("getWithParam", String.class);
        Method fetchName = SampleBean.class.getMethod("fetchName");

        // Positive cases
        assertTrue("getName() should be recognised as a getter", BeanUtil.isGetter(getName));
        assertTrue("isActive() should be recognised as a getter", BeanUtil.isGetter(isActive));

        // Negative cases
        assertFalse("getNothing() returns void and should not be a getter", BeanUtil.isGetter(getNothing));
        assertFalse("getWithParam(String) has a parameter and should not be a getter", BeanUtil.isGetter(getWithParam));
        assertFalse("fetchName() does not follow getter naming convention", BeanUtil.isGetter(fetchName));
    }
}
