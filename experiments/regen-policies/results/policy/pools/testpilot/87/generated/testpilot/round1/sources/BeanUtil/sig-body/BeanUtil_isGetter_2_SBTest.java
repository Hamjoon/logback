package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanUtil#isGetter(java.lang.reflect.Method)}.
 */
public class BeanUtil_isGetter_2_SBTest {

    // Sample class containing a variety of method signatures.
    private static class Sample {
        public String getName() { return ""; }
        public boolean isActive() { return true; }
        public Boolean isEnabled() { return Boolean.TRUE; }
        public void getVoid() {}
        public String getWithParam(String p) { return p; }
        public String isNotBoolean() { return ""; }
        public void setName(String name) {}
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases – valid getters
        Method getName = Sample.class.getMethod("getName");
        assertTrue("public String getName() should be recognised as a getter", BeanUtil.isGetter(getName));

        Method isActive = Sample.class.getMethod("isActive");
        assertTrue("public boolean isActive() should be recognised as a getter", BeanUtil.isGetter(isActive));

        Method isEnabled = Sample.class.getMethod("isEnabled");
        assertTrue("public Boolean isEnabled() should be recognised as a getter", BeanUtil.isGetter(isEnabled));

        // Negative cases – not getters
        Method getVoid = Sample.class.getMethod("getVoid");
        assertFalse("public void getVoid() must not be a getter (void return)", BeanUtil.isGetter(getVoid));

        Method getWithParam = Sample.class.getMethod("getWithParam", String.class);
        assertFalse("public String getWithParam(String) must not be a getter (has parameters)", BeanUtil.isGetter(getWithParam));

        Method isNotBoolean = Sample.class.getMethod("isNotBoolean");
        assertFalse("public String isNotBoolean() must not be a getter (is‑prefix with non‑boolean return)", BeanUtil.isGetter(isNotBoolean));

        Method setName = Sample.class.getMethod("setName", String.class);
        assertFalse("public void setName(String) must not be a getter (wrong prefix)", BeanUtil.isGetter(setName));
    }
}
