package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertySetter#setProperty(String, String)}.
 */
public class PropertySetter_setProperty_1_STest {

    /**
     * Verifies that {@code setProperty} correctly assigns values of various
     * types to a bean and that an unknown property results in a
     * {@link PropertySetterException}.
     */
    @Test
    public void testSetProperty() throws PropertySetterException {
        // ----- arrange -------------------------------------------------------
        SimpleBean bean = new SimpleBean();
        // PropertySetter now requires a BeanDescriptionCache and the target bean.
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), bean);

        // ----- act & assert: set a String property ---------------------------
        setter.setProperty("name", "testName");
        assertEquals("testName", bean.getName());

        // ----- act & assert: set an int property (String → int conversion) ---
        setter.setProperty("count", "42");
        assertEquals(42, bean.getCount());

        // ----- act & assert: set a boolean property (String → boolean) -------
        setter.setProperty("flag", "true");
        assertTrue(bean.isFlag());

        // ----- act & assert: unknown property should throw an exception -------
        try {
            setter.setProperty("nonExisting", "value");
            fail("Expected PropertySetterException for unknown property");
        } catch (PropertySetterException e) {
            // Verify that the exception message mentions the offending property name
            assertThat(e.getMessage(), Matchers.containsString("nonExisting"));
        }
    }

    // -----------------------------------------------------------------------
    // Simple bean used for the test. It extends ContextAwareBase only because
    // many Logback components expect a ContextAwareBase, but no context is
    // required for the property‑setting logic itself.
    // -----------------------------------------------------------------------
    public static class SimpleBean extends ch.qos.logback.core.spi.ContextAwareBase {
        private String name;
        private int count;
        private boolean flag;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }

        public void setFlag(boolean flag) {
            this.flag = flag;
        }

        public boolean isFlag() {
            return flag;
        }
    }
}
