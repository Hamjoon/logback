package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SBDTest {

    @Test
    public void testGetPropertyName() throws Exception {
        // -----------------------------------------------------------------
        // Dummy class containing a variety of bean‑style methods and one
        // non‑bean method. The methods are deliberately simple – we only need
        // their signatures so that we can obtain a java.lang.reflect.Method
        // instance for each.
        // -----------------------------------------------------------------
        class Dummy {
            public String getUserName() { return null; }
            public void setUserName(String name) {}
            public boolean isEnabled() { return false; }
            public void addItem(Object item) {}
            public void doSomething() {}
        }

        // --------------------------- getters ----------------------------
        Method getter = Dummy.class.getMethod("getUserName");
        assertEquals("userName", BeanUtil.getPropertyName(getter));

        // --------------------------- setters ----------------------------
        Method setter = Dummy.class.getMethod("setUserName", String.class);
        assertEquals("userName", BeanUtil.getPropertyName(setter));

        // --------------------------- is‑getter ---------------------------
        Method isGetter = Dummy.class.getMethod("isEnabled");
        assertEquals("enabled", BeanUtil.getPropertyName(isGetter));

        // --------------------------- adder -------------------------------
        Method adder = Dummy.class.getMethod("addItem", Object.class);
        assertEquals("item", BeanUtil.getPropertyName(adder));

        // --------------------------- non‑bean method --------------------
        Method nonBean = Dummy.class.getMethod("doSomething");
        assertNull("Non‑bean method should yield null property name", BeanUtil.getPropertyName(nonBean));
    }
}
