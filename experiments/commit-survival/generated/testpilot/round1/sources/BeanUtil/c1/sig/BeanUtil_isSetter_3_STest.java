package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class BeanUtil_isSetter_3_STest {

    // Sample bean used only for reflection in the test
    private static class Sample {
        private String name;
        private int age;

        public void setName(String name) { this.name = name; }
        public String getName() { return name; }

        public void setAge(int age) { this.age = age; }

        // Invalid: more than one parameter
        public void setInvalid(int a, String b) {}

        // Invalid: no parameters
        public void setNoParam() {}

        // Invalid: returns a value
        public int setWithReturn(String s) { return 0; }
    }

    @Test
    public void testIsSetter() throws Exception {
        // Positive cases – should be recognised as setters
        Method setName = Sample.class.getMethod("setName", String.class);
        Method setAge = Sample.class.getMethod("setAge", int.class);
        assertThat(BeanUtil.isSetter(setName), Matchers.is(true));
        assertThat(BeanUtil.isSetter(setAge), Matchers.is(true));

        // Negative cases – should NOT be recognised as setters
        Method getName = Sample.class.getMethod("getName");
        Method setInvalid = Sample.class.getMethod("setInvalid", int.class, String.class);
        Method setNoParam = Sample.class.getMethod("setNoParam");
        Method setWithReturn = Sample.class.getMethod("setWithReturn", String.class);

        assertThat(BeanUtil.isSetter(getName), Matchers.is(false));
        assertThat(BeanUtil.isSetter(setInvalid), Matchers.is(false));
        assertThat(BeanUtil.isSetter(setNoParam), Matchers.is(false));
        assertThat(BeanUtil.isSetter(setWithReturn), Matchers.is(false));
    }
}
