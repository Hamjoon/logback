package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_2_SDTest {

    /** Simple bean with properties of different types. */
    public static class SimpleBean {
        private String stringProp;
        private int intProp;
        private boolean boolProp;

        public String getStringProp() {
            return stringProp;
        }

        public void setStringProp(String stringProp) {
            this.stringProp = stringProp;
        }

        public int getIntProp() {
            return intProp;
        }

        public void setIntProp(int intProp) {
            this.intProp = intProp;
        }

        public boolean isBoolProp() {
            return boolProp;
        }

        public void setBoolProp(boolean boolProp) {
            this.boolProp = boolProp;
        }
    }

    @Test
    public void testSetProperty() throws Exception {
        // Arrange
        SimpleBean bean = new SimpleBean();
        Context context = Mockito.mock(Context.class);
        // The current Logback API expects a BeanDescriptionCache as the first argument.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, bean, context);

        // Act – set properties of various types
        setter.setProperty("stringProp", "hello world");
        setter.setProperty("intProp", "42");
        setter.setProperty("boolProp", "true");

        // Assert – values have been correctly converted and assigned
        assertEquals("hello world", bean.getStringProp());
        assertEquals(42, bean.getIntProp());
        assertTrue(bean.isBoolProp());

        // Act & Assert – unknown property should raise an exception
        try {
            setter.setProperty("nonExisting", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            assertThat(e.getMessage(), containsString("nonExisting"));
        }

        // Act & Assert – invalid conversion (non‑numeric int) should raise an exception
        try {
            setter.setProperty("intProp", "notANumber");
            fail("Expected PropertySetterException for invalid int conversion");
        } catch (PropertySetterException e) {
            assertThat(e.getMessage(), containsString("intProp"));
        }
    }
}
