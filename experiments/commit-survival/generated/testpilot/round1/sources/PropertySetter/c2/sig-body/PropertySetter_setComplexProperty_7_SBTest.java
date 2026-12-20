package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertySetter#setComplexProperty(String, Object)}.
 * The test covers the normal path (setter found and invoked) and the
 * warning path when no matching setter method exists.
 */
public class PropertySetter_setComplexProperty_7_SBTest {

    /** Simple bean with a single writable property. */
    public static class TestBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    /**
     * Subclass of {@link PropertySetter} that records warnings and errors
     * instead of sending them to a real {@link ch.qos.logback.core.spi.Context}.
     */
    public static class RecordingPropertySetter extends PropertySetter {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        public RecordingPropertySetter(Object obj) {
            super(obj);
        }

        @Override
        protected void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        protected void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }
    }

    @Test
    public void testSetComplexProperty() {
        // ----- successful property setting ---------------------------------
        TestBean bean = new TestBean();
        RecordingPropertySetter setter = new RecordingPropertySetter(bean);

        // invoke the method under test
        setter.setComplexProperty("foo", "hello world");

        // verify that the bean's property was set
        assertEquals("hello world", bean.getFoo());

        // no warnings or errors should have been recorded
        assertTrue("No warnings expected on success", setter.warnings.isEmpty());
        assertTrue("No errors expected on success", setter.errors.isEmpty());

        // ----- missing setter method – should generate a warning -------------
        setter.setComplexProperty("nonExisting", "value");

        // a warning must have been recorded containing the property name
        assertThat("A warning about missing setter is expected",
                setter.warnings,
                Matchers.hasItem(Matchers.containsString("Not setter method for property [nonExisting]")));

        // ----- type‑mismatch case – sanity check should fail and warn ----------
        // The bean's setter expects a String; we pass an Integer.
        int previousWarningCount = setter.warnings.size();
        setter.setComplexProperty("foo", 12345); // Integer, not assignable to String

        // The property must remain unchanged
        assertEquals("hello world", bean.getFoo());

        // A new warning must have been added (type mismatch)
        assertEquals("One additional warning expected for type mismatch",
                previousWarningCount + 1, setter.warnings.size());
    }
}
