package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class BeanUtil_isAdder_1_SBDTest {

    // Helper class containing various method signatures for the test
    private static class SampleBean {
        // Valid adder: starts with "add", one parameter, void return
        public void addItem(String item) {}

        // Invalid: two parameters
        public void addItem(String item, int count) {}

        // Invalid: non‑void return type
        public String addItemReturn(String item) { return item; }

        // Invalid: correct signature but wrong prefix
        public void setItem(String item) {}
    }

    @Test
    public void testIsAdder() throws Exception {
        Method validAdder = SampleBean.class.getMethod("addItem", String.class);
        Method twoParams = SampleBean.class.getMethod("addItem", String.class, int.class);
        Method nonVoid = SampleBean.class.getMethod("addItemReturn", String.class);
        Method wrongPrefix = SampleBean.class.getMethod("setItem", String.class);

        // Expected true for the proper adder method
        assertTrue("Method addItem should be recognised as an adder", BeanUtil.isAdder(validAdder));

        // All other variations must be rejected
        assertFalse("Method addItem with two parameters should not be an adder", BeanUtil.isAdder(twoParams));
        assertFalse("Method addItemReturn with non‑void return type should not be an adder", BeanUtil.isAdder(nonVoid));
        assertFalse("Method setItem with wrong prefix should not be an adder", BeanUtil.isAdder(wrongPrefix));
    }
}
