package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isGetter_2_STest {

    // Helper class containing a variety of methods to be inspected by BeanUtil.isGetter
    private static class SampleBean {
        public String getName() { return "test"; }          // valid getter
        public boolean isActive() { return true; }        // valid boolean getter
        public void setName(String name) {}               // not a getter (has parameter)
        public String get() { return "no"; }              // not a getter (no property name)
        public boolean is() { return false; }           // not a getter (no property name)
        // getClass() is inherited from java.lang.Object; we don't redeclare it
    }

    @Test
    public void testIsGetter() throws Exception {
        // Positive cases
        Method getName = SampleBean.class.getMethod("getName");
        Method isActive = SampleBean.class.getMethod("isActive");
        assertTrue("public getName() should be recognised as a getter", BeanUtil.isGetter(getName));
        assertTrue("public isActive() should be recognised as a boolean getter", BeanUtil.isGetter(isActive));

        // Negative cases
        Method setName = SampleBean.class.getMethod("setName", String.class);
        Method getNoProp = SampleBean.class.getMethod("get");
        Method isNoProp = SampleBean.class.getMethod("is");
        Method getClassMethod = Object.class.getMethod("getClass");
        assertFalse("setName(String) has a parameter and must not be a getter", BeanUtil.isGetter(setName));
        assertFalse("get() without a property name must not be a getter", BeanUtil.isGetter(getNoProp));
        assertFalse("is() without a property name must not be a getter", BeanUtil.isGetter(isNoProp));
        assertFalse("Object.getClass() must not be considered a getter", BeanUtil.isGetter(getClassMethod));
    }
}
