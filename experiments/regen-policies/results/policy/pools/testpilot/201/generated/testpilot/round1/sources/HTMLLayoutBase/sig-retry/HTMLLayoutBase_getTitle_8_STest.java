package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests for {@link HTMLLayoutBase#getTitle()} and {@link HTMLLayoutBase#setTitle(String)}.
 *
 * The original test failed because {@code HTMLLayoutBase} is abstract and requires an
 * implementation of {@code getDefaultConverterSupplierMap()}.  This test provides a
 * minimal concrete subclass that implements all abstract methods, allowing the
 * title‑related behaviour to be exercised.
 */
public class HTMLLayoutBase_getTitle_8_STest {

    /** Minimal concrete implementation of {@link HTMLLayoutBase} for testing purposes. */
    private static class TestHTMLLayout extends HTMLLayoutBase {

        @Override
        public String getHeader() {
            return null;
        }

        @Override
        public String getFooter() {
            return null;
        }

        @Override
        public String doLayout(Object event) {
            return null;
        }

        /**
         * {@code HTMLLayoutBase} declares this method as abstract.  For the test we can
         * safely return an empty map because the converter map is not used.
         */
        @Override
        protected Map<String, Supplier<?>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetTitle() {
        // Instance without setting a title – should return the default title defined in HTMLLayoutBase
        HTMLLayoutBase defaultLayout = new TestHTMLLayout();
        assertEquals("The default title should be 'Logback'",
                     "Logback", defaultLayout.getTitle());

        // Instance with a custom title – should return the value set via setTitle()
        HTMLLayoutBase customLayout = new TestHTMLLayout();
        String expectedTitle = "My Custom Title";
        customLayout.setTitle(expectedTitle);
        assertEquals("The title returned by getTitle() should match the value set via setTitle()",
                     expectedTitle, customLayout.getTitle());
    }
}
