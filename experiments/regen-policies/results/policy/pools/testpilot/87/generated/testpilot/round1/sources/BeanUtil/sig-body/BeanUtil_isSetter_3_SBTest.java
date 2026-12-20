package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_SBTest {

    // Simple bean used only for reflection in the test
    private static class TestBean {
        public void setValid(String value) { }                 // valid setter
        public void setTooMany(String a, String b) { }        // invalid: >1 param
        public int setWrongReturn(String value) { return 0; } // invalid: non‑void return
        public void getNotASetter(String value) { }           // invalid: name does not start with "set"
    }

    @Test
    public void testIsSetter() throws Exception {
        Method valid = TestBean.class.getMethod("setValid", String.class);
        Method tooMany = TestBean.class.getMethod("setTooMany", String.class, String.class);
        Method wrongReturn = TestBean.class.getMethod("setWrongReturn", String.class);
        Method notASetter = TestBean.class.getMethod("getNotASetter", String.class);

        // Positive case
        assertTrue("setValid should be recognised as a setter", BeanUtil.isSetter(valid));

        // Negative cases
        assertFalse("setTooMany should NOT be recognised as a setter (parameter count)", BeanUtil.isSetter(tooMany));
        assertFalse("setWrongReturn should NOT be recognised as a setter (return type)", BeanUtil.isSetter(wrongReturn));
        assertFalse("getNotASetter should NOT be recognised as a setter (method name)", BeanUtil.isSetter(notASetter));
    }
}
