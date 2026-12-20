package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SBTest {

    // Helper class that defines a variety of accessor‑style methods.
    private static class Dummy {
        public String getFoo() { return null; }
        public void setBar(String bar) {}
        public boolean isBaz() { return false; }
        public void addQuux(Object o) {}
        // Not a bean accessor – should yield null after processing.
        public void doSomething() {}
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // Obtain Method objects via reflection.
        Method getFoo   = Dummy.class.getMethod("getFoo");
        Method setBar   = Dummy.class.getMethod("setBar", String.class);
        Method isBaz    = Dummy.class.getMethod("isBaz");
        Method addQuux  = Dummy.class.getMethod("addQuux", Object.class);
        Method doSomething = Dummy.class.getMethod("doSomething");

        // Verify that BeanUtil correctly derives the property name.
        assertEquals("foo",  BeanUtil.getPropertyName(getFoo));
        assertEquals("bar",  BeanUtil.getPropertyName(setBar));
        assertEquals("baz",  BeanUtil.getPropertyName(isBaz));
        assertEquals("quux", BeanUtil.getPropertyName(addQuux));

        // For a method that does not match any known prefix the result should be null.
        assertNull(BeanUtil.getPropertyName(doSomething));
    }
}
