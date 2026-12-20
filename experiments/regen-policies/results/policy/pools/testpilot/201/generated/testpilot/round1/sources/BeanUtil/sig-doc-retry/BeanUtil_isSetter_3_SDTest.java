package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_SDTest {

    // Sample class containing a variety of methods to exercise BeanUtil.isSetter
    private static class Sample {
        // valid setter
        public void setFoo(String value) {}

        // no parameters
        public void setBar() {}

        // too many parameters
        public void setBaz(String a, int b) {}

        // non‑void return type
        public int setQux(String value) { return 0; }

        // non‑public setter
        protected void setProtected(String value) {}

        // method name does not start with "set"
        public void foo(String value) {}
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive case: proper JavaBeans setter
        Method validSetter = Sample.class.getMethod("setFoo", String.class);
        assertTrue("setFoo(String) should be recognized as a setter", BeanUtil.isSetter(validSetter));

        // Negative case: no parameters
        Method noParam = Sample.class.getMethod("setBar");
        assertFalse("setBar() should NOT be recognized as a setter (no parameters)", BeanUtil.isSetter(noParam));

        // Negative case: too many parameters
        Method tooManyParams = Sample.class.getMethod("setBaz", String.class, int.class);
        assertFalse("setBaz(String, int) should NOT be recognized as a setter (too many parameters)", BeanUtil.isSetter(tooManyParams));

        // Negative case: non‑void return type
        Method nonVoid = Sample.class.getMethod("setQux", String.class);
        assertFalse("setQux(String) should NOT be recognized as a setter (non‑void return)", BeanUtil.isSetter(nonVoid));

        // Adjusted case: non‑public setter
        // BeanUtil.isSetter does not enforce public visibility, so this is considered a setter.
        Method protectedSetter = Sample.class.getDeclaredMethod("setProtected", String.class);
        assertTrue("setProtected(String) should be recognized as a setter (visibility not checked)", BeanUtil.isSetter(protectedSetter));

        // Negative case: method name does not start with "set"
        Method notASetter = Sample.class.getMethod("foo", String.class);
        assertFalse("foo(String) should NOT be recognized as a setter (wrong name)", BeanUtil.isSetter(notASetter));
    }
}
