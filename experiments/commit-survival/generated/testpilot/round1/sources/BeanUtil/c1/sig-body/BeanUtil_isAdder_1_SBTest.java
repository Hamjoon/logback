package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SBTest {

    // Helper class containing various method signatures to be inspected.
    private static class Dummy {
        // Correct adder: starts with "add", one parameter, void return.
        public void addItem(String item) { }

        // Wrong: two parameters.
        public void addItem(String item, int count) { }

        // Wrong: non‑void return type.
        public int addItemReturnInt(String item) { return 0; }

        // Wrong: does not start with "add".
        public void setItem(String item) { }
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case – should be recognised as an adder.
        Method correctAdder = Dummy.class.getMethod("addItem", String.class);
        assertTrue("Method addItem(String) should be identified as an adder",
                BeanUtil.isAdder(correctAdder));

        // Negative case – more than one parameter.
        Method tooManyParams = Dummy.class.getMethod("addItem", String.class, int.class);
        assertFalse("Method addItem(String, int) should NOT be identified as an adder",
                BeanUtil.isAdder(tooManyParams));

        // Negative case – non‑void return type.
        Method nonVoidReturn = Dummy.class.getMethod("addItemReturnInt", String.class);
        assertFalse("Method addItemReturnInt(String) should NOT be identified as an adder",
                BeanUtil.isAdder(nonVoidReturn));

        // Negative case – name does not start with the adder prefix.
        Method wrongName = Dummy.class.getMethod("setItem", String.class);
        assertFalse("Method setItem(String) should NOT be identified as an adder",
                BeanUtil.isAdder(wrongName));
    }
}
