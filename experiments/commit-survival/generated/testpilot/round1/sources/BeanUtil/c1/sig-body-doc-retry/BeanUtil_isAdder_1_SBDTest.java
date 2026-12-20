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
        // Different name because Java does not allow overloading by return type alone.
        public int addItemInt(String item) { return 0; }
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
        Method intReturn = TestBean.class.getMethod("addItemInt", String.class);
        assertNotNull("int‑returning addItemInt method not found", intReturn);
        assertThat(BeanUtil.isAdder(intReturn), is(false));

        // Negative case: method name does not start with "add"
        Method wrongName = TestBean.class.getMethod("setItem", String.class);
        assertThat(BeanUtil.isAdder(wrongName), is(false));

        // Negative case: method is private (still should be evaluated based on signature)
        Method privateAdder = TestBean.class.getDeclaredMethod("addSecret", Object.class);
        assertThat(BeanUtil.isAdder(privateAdder), is(true));
    }
}
