package ch.qos.logback.core.joran.util.beans;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

public class BeanUtil_isAdder_1_STest {

    // Helper class containing a variety of methods to exercise BeanUtil.isAdder
    static class TestBean {
        // Correct adder: starts with "add", one parameter, void return type
        public void addItem(String item) {}

        // Too many parameters
        public void addItem(String item, int count) {}

        // Wrong return type (should be void)
        public String addItemReturn(String item) { return ""; }

        // Not an adder (different prefix)
        public void setItem(String item) {}

        // No parameters
        public void add() {}
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case: proper adder method
        Method properAdder = TestBean.class.getMethod("addItem", String.class);
        assertTrue("Method addItem(String) should be recognised as an adder", BeanUtil.isAdder(properAdder));

        // Negative case: too many parameters
        Method tooManyParams = TestBean.class.getMethod("addItem", String.class, int.class);
        assertFalse("Method addItem(String, int) should NOT be recognised as an adder", BeanUtil.isAdder(tooManyParams));

        // Negative case: wrong return type
        Method wrongReturn = TestBean.class.getMethod("addItemReturn", String.class);
        assertFalse("Method addItemReturn(String) with non‑void return should NOT be recognised as an adder", BeanUtil.isAdder(wrongReturn));

        // Negative case: different prefix
        Method notAdder = TestBean.class.getMethod("setItem", String.class);
        assertFalse("Method setItem(String) should NOT be recognised as an adder", BeanUtil.isAdder(notAdder));

        // Negative case: no parameters
        Method noParams = TestBean.class.getMethod("add");
        assertFalse("Method add() with no parameters should NOT be recognised as an adder", BeanUtil.isAdder(noParams));

        // Edge case: null argument (should safely return false, not throw)
        assertFalse("null argument should return false", BeanUtil.isAdder(null));
    }
}
