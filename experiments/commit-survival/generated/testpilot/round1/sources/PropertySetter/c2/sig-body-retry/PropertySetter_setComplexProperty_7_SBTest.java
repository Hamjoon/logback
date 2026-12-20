package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.PropertySetterException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link PropertySetter#setComplexProperty(String, Object)}.
 * The test covers the normal path (setter found and invoked) and the
 * warning/error paths when no matching setter method exists or when a
 * type‑mismatch occurs.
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
            // PropertySetter's public constructor expects a BeanDescriptionCache
            // and the target object.
            super(BeanDescriptionCache.getInstance(), obj);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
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
                Matchers.hasItem(Matchers.containsString(
                        "No setter method for property [nonExisting]")));

        // ----- type‑mismatch case – should generate an error ----------
        // The bean's setter expects a String; we pass an Integer.
        int previousErrorCount = setter.errors.size();
        setter.setComplexProperty("foo", 12345); // Integer, not assignable to String

        // The property must remain unchanged
        assertEquals("hello world", bean.getFoo());

        // A new error must have been added (type mismatch)
        assertEquals("One additional error expected for type mismatch",
                previousErrorCount + 1, setter.errors.size());
    }
}
