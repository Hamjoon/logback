package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.argThat;

public class PropertySetter_setProperty_1_SBTest {

    // Simple bean with a single writable property
    public static class SimpleBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    @Test
    public void testSetProperty() {
        // -----------------------------------------------------------------
        // 1. Happy‑path: a matching setter is found and the value is applied.
        // -----------------------------------------------------------------
        SimpleBean bean = new SimpleBean();
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean);
        setter.setProperty("foo", "bar");
        assertEquals("bar", bean.getFoo());

        // ---------------------------------------------------------------
        // 2. Null value: the method should return silently and not warn.
        // ---------------------------------------------------------------
        PropertySetter spySetterNull = Mockito.spy(new PropertySetter(cache, bean));
        spySetterNull.setProperty("foo", null);
        // addWarn is defined in ContextAwareBase (super‑class of PropertySetter)
        Mockito.verify(spySetterNull, Mockito.never()).addWarn(Mockito.anyString());

        // -----------------------------------------------------------------
        // 3. No matching setter: a warning must be emitted.
        // -----------------------------------------------------------------
        PropertySetter spySetterMissing = Mockito.spy(new PropertySetter(cache, bean));
        spySetterMissing.setProperty("nonexistent", "value");
        // Verify that a warning containing the expected text was logged.
        Mockito.verify(spySetterMissing).addWarn(argThat(
                (String msg) -> msg != null && msg.contains("No setter for property [nonexistent]")));
        // Ensure the bean's state has not been altered by the failed call.
        assertThat(bean.getFoo(), is("bar"));
    }
}
