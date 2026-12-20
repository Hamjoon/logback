package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BeanUtil_isSetter_3_SDTest {

    // Sample class containing a variety of methods to exercise BeanUtil.isSetter
    private static class Sample {
        public void setName(String name) { }
        public void setAge(int age) { }
        public void setFlag(boolean flag) { }
        public void setNoParam() { }
        public void setTwoParams(String a, int b) { }
        public String getName() { return null; }
        public static void setStatic(String s) { }
        private void setPrivate(String s) { }
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive cases – proper JavaBean setters
        Method mSetName = Sample.class.getMethod("setName", String.class);
        Method mSetAge = Sample.class.getMethod("setAge", int.class);
        Method mSetFlag = Sample.class.getMethod("setFlag", boolean.class);

        assertThat(BeanUtil.isSetter(mSetName), is(true));
        assertThat(BeanUtil.isSetter(mSetAge), is(true));
        assertThat(BeanUtil.isSetter(mSetFlag), is(true));

        // Negative cases – not setters according to the JavaBean spec,
        // but BeanUtil.isSetter treats static and private methods as setters.
        Method mNoParam = Sample.class.getMethod("setNoParam");
        Method mTwoParams = Sample.class.getMethod("setTwoParams", String.class, int.class);
        Method mGetName = Sample.class.getMethod("getName");
        Method mStatic = Sample.class.getMethod("setStatic", String.class);
        Method mPrivate = Sample.class.getDeclaredMethod("setPrivate", String.class); // private method

        assertThat(BeanUtil.isSetter(mNoParam), is(false));
        assertThat(BeanUtil.isSetter(mTwoParams), is(false));
        assertThat(BeanUtil.isSetter(mGetName), is(false));

        // BeanUtil does not filter out static or non‑public methods, so they are considered setters.
        assertThat(BeanUtil.isSetter(mStatic), is(true));
        assertThat(BeanUtil.isSetter(mPrivate), is(true));
    }
}
