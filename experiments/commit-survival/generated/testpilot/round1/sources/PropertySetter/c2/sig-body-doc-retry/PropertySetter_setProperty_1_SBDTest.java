package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.beans.BeanUtil;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_1_SBDTest {

    /** Simple bean used for the tests. */
    public static class TestBean {
        private String stringProp;
        private int intProp;
        private boolean boolProp;

        public void setStringProp(String stringProp) {
            this.stringProp = stringProp;
        }

        public String getStringProp() {
            return stringProp;
        }

        public void setIntProp(int intProp) {
            this.intProp = intProp;
        }

        public int getIntProp() {
            return intProp;
        }

        public void setBoolProp(boolean boolProp) {
            this.boolProp = boolProp;
        }

        public boolean isBoolProp() {
            return boolProp;
        }
    }

    @Test
    public void testSetProperty() {
        // Arrange: a bean and a spied PropertySetter so we can verify warnings
        TestBean bean = new TestBean();
        PropertySetter setter = Mockito.spy(new PropertySetter(new BeanDescriptionCache(), bean));

        // Act & Assert: set a String property
        setter.setProperty("stringProp", "hello");
        assertEquals("hello", bean.getStringProp());

        // Act & Assert: set an int property (String -> int conversion)
        setter.setProperty("intProp", "42");
        assertEquals(42, bean.getIntProp());

        // Act & Assert: set a boolean property (String -> boolean conversion)
        setter.setProperty("boolProp", "true");
        assertTrue(bean.isBoolProp());

        // Act: pass a null value – should be ignored and produce no warning
        bean.setStringProp("unchanged");
        setter.setProperty("stringProp", null);
        assertEquals("unchanged", bean.getStringProp());

        // Reset interactions to isolate the next verification
        Mockito.reset(setter);

        // Act: attempt to set a non‑existent property
        setter.setProperty("nonexistent", "value");

        // Assert: a warning about the missing setter must have been logged
        Mockito.verify(setter, times(1)).addWarn(contains("No setter for property [nonexistent]"));
    }
}
