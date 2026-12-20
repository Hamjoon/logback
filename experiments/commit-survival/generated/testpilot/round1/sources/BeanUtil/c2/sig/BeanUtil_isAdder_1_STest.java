package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanUtil#isAdder(java.lang.reflect.Method)}.
 */
public class BeanUtil_isAdder_1_STest {

    // Simple bean with a variety of methods to exercise the isAdder logic.
    private static class TestBean {
        // Valid adder: name starts with "add", exactly one parameter, returns void.
        public void addItem(String item) { }

        // Invalid: too many parameters.
        public void addItem(String item, int count) { }

        // Invalid: returns a value (non‑void).
        public String addItem2(String item) { return item; }

        // Invalid: not an "add" method.
        public void setItem(String item) { }
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case – should be recognised as an adder.
        Method validAdder = TestBean.class.getMethod("addItem", String.class);
        assertTrue("Method addItem(String) should be recognised as an adder", BeanUtil.isAdder(validAdder));

        // Negative case – too many parameters.
        Method tooManyParams = TestBean.class.getMethod("addItem", String.class, int.class);
        assertFalse("Method addItem(String,int) should NOT be recognised as an adder", BeanUtil.isAdder(tooManyParams));

        // Negative case – returns a value.
        Method returnsValue = TestBean.class.getMethod("addItem2", String.class);
        assertFalse("Method addItem2(String) returns a value and should NOT be recognised as an adder", BeanUtil.isAdder(returnsValue));

        // Negative case – name does not start with "add".
        Method notAnAdder = TestBean.class.getMethod("setItem", String.class);
        assertFalse("Method setItem(String) does not start with 'add' and should NOT be recognised as an adder", BeanUtil.isAdder(notAnAdder));
    }
}
