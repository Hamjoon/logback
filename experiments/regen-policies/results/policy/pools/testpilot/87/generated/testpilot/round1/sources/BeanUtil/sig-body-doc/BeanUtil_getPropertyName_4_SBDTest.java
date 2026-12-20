package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BeanUtil_getPropertyName_4_SBDTest {

    // Dummy class that contains a variety of bean‑style methods
    private static class Dummy {
        public String getFooBar() { return null; }
        public void setFooBar(String value) { }
        public boolean isActive() { return false; }
        public void addListener(Object listener) { }
        public void unrelatedMethod() { }
    }

    @Test
    public void testGetPropertyName() throws Exception {
        // obtain Method objects via reflection
        Method getter = Dummy.class.getMethod("getFooBar");
        Method setter = Dummy.class.getMethod("setFooBar", String.class);
        Method isGetter = Dummy.class.getMethod("isActive");
        Method adder = Dummy.class.getMethod("addListener", Object.class);
        Method unrelated = Dummy.class.getMethod("unrelatedMethod");

        // verify that BeanUtil correctly extracts the property name
        assertThat(BeanUtil.getPropertyName(getter),   is("fooBar"));
        assertThat(BeanUtil.getPropertyName(setter),   is("fooBar"));
        assertThat(BeanUtil.getPropertyName(isGetter), is("active"));
        assertThat(BeanUtil.getPropertyName(adder),    is("listener"));

        // a method that does not match any bean prefix should yield null
        assertThat(BeanUtil.getPropertyName(unrelated), nullValue());
    }
}
