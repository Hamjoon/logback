package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BeanUtil_getPropertyName_4_SBTest {

    // Dummy class containing methods with various bean‑style prefixes
    private static class Dummy {
        public String getFoo() { return null; }
        public void setBar(String bar) {}
        public boolean isActive() { return false; }
        public void addItem(Object item) {}
        public void somethingElse() {}
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // getFoo -> "foo"
        Method getFoo = Dummy.class.getMethod("getFoo");
        assertEquals("foo", BeanUtil.getPropertyName(getFoo));

        // setBar -> "bar"
        Method setBar = Dummy.class.getMethod("setBar", String.class);
        assertEquals("bar", BeanUtil.getPropertyName(setBar));

        // isActive -> "active"
        Method isActive = Dummy.class.getMethod("isActive");
        assertEquals("active", BeanUtil.getPropertyName(isActive));

        // addItem -> "item"
        Method addItem = Dummy.class.getMethod("addItem", Object.class);
        assertEquals("item", BeanUtil.getPropertyName(addItem));

        // somethingElse (no bean prefix) -> null
        Method somethingElse = Dummy.class.getMethod("somethingElse");
        assertNull(BeanUtil.getPropertyName(somethingElse));
    }
}
