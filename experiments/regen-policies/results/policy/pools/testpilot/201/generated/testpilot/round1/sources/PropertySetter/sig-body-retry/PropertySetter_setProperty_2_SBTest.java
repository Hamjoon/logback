package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

public class PropertySetter_setProperty_2_SBTest {

    // Simple bean used for the test
    public static class MyBean {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testSetProperty() {
        // -----------------------------------------------------------------
        // 1. Normal property setting
        // -----------------------------------------------------------------
        MyBean bean = new MyBean();

        // PropertySetter now requires a BeanDescriptionCache instance.
        // The cache needs a Context; we can supply a mock Context.
        Context mockContext = mock(Context.class);
        BeanDescriptionCache cache = new BeanDescriptionCache(mockContext);
        PropertySetter setter = new PropertySetter(cache, bean);

        setter.setProperty("name", "firstValue");
        assertEquals("firstValue", bean.getName());

        // -----------------------------------------------------------------
        // 2. Null value – should be ignored and leave the property unchanged
        // -----------------------------------------------------------------
        setter.setProperty("name", null);
        assertEquals("firstValue", bean.getName());

        // -----------------------------------------------------------------
        // 3. Missing setter – a warning must be emitted via addWarn(...)
        // -----------------------------------------------------------------
        // Spy on the PropertySetter to capture the protected addWarn call.
        PropertySetter spySetter = Mockito.spy(new PropertySetter(cache, bean));

        // invoke with a property that does not exist on MyBean
        spySetter.setProperty("nonexistent", "123");

        // Verify that addWarn was called with a message containing the expected text.
        verify(spySetter, times(1)).addWarn(contains("No setter for property [nonexistent]"));
    }
}
