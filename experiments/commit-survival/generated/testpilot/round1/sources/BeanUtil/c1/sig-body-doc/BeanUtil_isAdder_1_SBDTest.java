package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BeanUtil#isAdder(java.lang.reflect.Method)}.
 */
public class BeanUtil_isAdder_1_SBDTest {

    // Helper class containing various method signatures to be inspected.
    private static class TestBean {
        public void addItem(String item) { }
        public void addItem(String item, int count) { }
        public int addItem(String item) { return 0; }
        public void setItem(String item) { }
        private void addSecret(Object o) { }
    }

    @Test
    public void testIsAdder() throws Exception {
        // Positive case: one parameter, void return, name starts with "add"
        Method positive = TestBean.class.getMethod("addItem", String.class);
        assertThat(BeanUtil.isAdder(positive), is(true));

        // Negative case: more than one parameter
        Method tooManyParams = TestBean.class.getMethod("addItem", String.class, int.class);
        assertThat(BeanUtil.isAdder(tooManyParams), is(false));

        // Negative case: non‑void return type
        Method nonVoidReturn = TestBean.class.getMethod("addItem", String.class);
        // Need a distinct method with same name but different return; retrieve via declared methods
        Method nonVoid = TestBean.class.getDeclaredMethod("addItem", String.class);
        // The above returns the void version; to get the int‑returning version we use getDeclaredMethods loop
        Method intReturn = null;
        for (Method m : TestBean.class.getDeclaredMethods()) {
            if (m.getName().equals("addItem") && m.getReturnType() == int.class) {
                intReturn = m;
                break;
            }
        }
        assertNotNull("int‑returning addItem method not found", intReturn);
        assertThat(BeanUtil.isAdder(intReturn), is(false));

        // Negative case: method name does not start with "add"
        Method wrongName = TestBean.class.getMethod("setItem", String.class);
        assertThat(BeanUtil.isAdder(wrongName), is(false));

        // Negative case: method is private (still should be evaluated based on signature)
        Method privateAdder = TestBean.class.getDeclaredMethod("addSecret", Object.class);
        assertThat(BeanUtil.isAdder(privateAdder), is(true));
    }
}
