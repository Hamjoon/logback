package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertySetter#addComplexProperty(String, Object)}.
 */
public class PropertySetter_addComplexProperty_4_SBTest {

    // Simple bean with an "addFoo" method
    public static class MyBean {
        private MyNested nested;

        public void addFoo(MyNested foo) {
            this.nested = foo;
        }

        public MyNested getNested() {
            return nested;
        }
    }

    // Dummy complex property class
    public static class MyNested {
    }

    /**
     * Subclass of {@link PropertySetter} that records the last error message
     * passed to {@code addError}. This allows us to assert on error handling
     * without needing a full Logback context.
     */
    public static class TestablePropertySetter extends PropertySetter {
        String lastError;

        public TestablePropertySetter(Object obj) {
            // PropertySetter now requires a BeanDescriptionCache instance.
            super(new BeanDescriptionCache(), obj);
        }

        @Override
        public void addError(String msg) {
            this.lastError = msg;
            // still delegate to the original implementation (which logs to the context)
            super.addError(msg);
        }
    }

    @Test
    public void testAddComplexProperty() {
        // ----- Successful addition -------------------------------------------------
        MyBean bean = new MyBean();
        TestablePropertySetter setter = new TestablePropertySetter(bean);
        MyNested nested = new MyNested();

        // invoke the method under test
        setter.addComplexProperty("Foo", nested);

        // verify that the bean received the complex property via its addFoo method
        assertSame("The nested object should be set on the bean", nested, bean.getNested());

        // no error should have been recorded
        assertNull("No error should be recorded for a successful add", setter.lastError);

        // ----- Failure when no matching adder method exists -------------------------
        setter.lastError = null; // reset

        // attempt to add a property for which there is no "addBar" method
        setter.addComplexProperty("Bar", nested);

        // an error message should have been captured
        assertNotNull("An error should be recorded when the adder method is missing", setter.lastError);
        assertThat("Error message should mention the missing method",
                setter.lastError, Matchers.containsString("Could not find method [addBar]"));
    }
}
