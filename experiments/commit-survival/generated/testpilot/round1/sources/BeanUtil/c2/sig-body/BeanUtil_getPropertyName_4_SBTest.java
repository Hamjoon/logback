package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_getPropertyName_4_SBTest {

    // Dummy class containing various method signatures to be inspected by BeanUtil#getPropertyName
    private static class Dummy {
        public String getFoo() { return null; }
        public boolean isBar() { return false; }
        public void setBaz(String baz) {}
        public void addQuux(Object quux) {}
        public String getURL() { return null; }   // tests handling of an all‑caps property name
        public void doSomething() {}
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // getter -> property name "foo"
        Method getFoo = Dummy.class.getMethod("getFoo");
        assertEquals("foo", BeanUtil.getPropertyName(getFoo));

        // boolean getter with "is" prefix -> property name "bar"
        Method isBar = Dummy.class.getMethod("isBar");
        assertEquals("bar", BeanUtil.getPropertyName(isBar));

        // setter -> property name "baz"
        Method setBaz = Dummy.class.getMethod("setBaz", String.class);
        assertEquals("baz", BeanUtil.getPropertyName(setBaz));

        // adder -> property name "quux"
        Method addQuux = Dummy.class.getMethod("addQuux", Object.class);
        assertEquals("quux", BeanUtil.getPropertyName(addQuux));

        // getter with all‑caps property name -> should become "URL" (lower‑camel case keeps the first
        // character as‑is when the second character is also uppercase)
        Method getURL = Dummy.class.getMethod("getURL");
        assertEquals("URL", BeanUtil.getPropertyName(getURL));

        // method with no recognised prefix -> should return null
        Method doSomething = Dummy.class.getMethod("doSomething");
        assertNull(BeanUtil.getPropertyName(doSomething));
    }
}
