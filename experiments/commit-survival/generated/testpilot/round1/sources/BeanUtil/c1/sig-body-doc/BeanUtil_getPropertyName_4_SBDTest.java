package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanUtil#getPropertyName(java.lang.reflect.Method)}.
 */
public class BeanUtil_getPropertyName_4_SBDTest {

    // A simple bean‑like class used only for obtaining Method objects.
    private static class DummyBean {
        public String getFooBar() { return null; }
        public void setFooBar(String value) { }
        public boolean isActive() { return false; }
        public void addListener(Object listener) { }
        public void unrelatedMethod() { }
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // getter
        Method getter = DummyBean.class.getMethod("getFooBar");
        assertEquals("fooBar", BeanUtil.getPropertyName(getter));

        // setter
        Method setter = DummyBean.class.getMethod("setFooBar", String.class);
        assertEquals("fooBar", BeanUtil.getPropertyName(setter));

        // boolean “is” getter
        Method isGetter = DummyBean.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(isGetter));

        // adder
        Method adder = DummyBean.class.getMethod("addListener", Object.class);
        assertEquals("listener", BeanUtil.getPropertyName(adder));

        // method that does not match any bean prefix – should return null
        Method unrelated = DummyBean.class.getMethod("unrelatedMethod");
        assertNull(BeanUtil.getPropertyName(unrelated));
    }
}
