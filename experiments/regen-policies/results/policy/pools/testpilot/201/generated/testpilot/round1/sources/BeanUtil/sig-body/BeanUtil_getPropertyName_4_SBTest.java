package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SBTest {

    // Dummy class containing various accessor‑style methods
    private static class Dummy {
        public String getFoo() { return null; }
        public void setBar(String bar) { }
        public boolean isBaz() { return false; }
        public void addQuux(Object o) { }
        public void doSomething() { }
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // happy‑path getters / setters / is‑methods / adders
        Method getFoo = Dummy.class.getMethod("getFoo");
        Method setBar = Dummy.class.getMethod("setBar", String.class);
        Method isBaz = Dummy.class.getMethod("isBaz");
        Method addQuux = Dummy.class.getMethod("addQuux", Object.class);

        assertEquals("foo", BeanUtil.getPropertyName(getFoo));
        assertEquals("bar", BeanUtil.getPropertyName(setBar));
        assertEquals("baz", BeanUtil.getPropertyName(isBaz));
        assertEquals("quux", BeanUtil.getPropertyName(addQuux));

        // method that does not match any known prefix – should yield null
        Method doSomething = Dummy.class.getMethod("doSomething");
        assertNull(BeanUtil.getPropertyName(doSomething));
    }
}
