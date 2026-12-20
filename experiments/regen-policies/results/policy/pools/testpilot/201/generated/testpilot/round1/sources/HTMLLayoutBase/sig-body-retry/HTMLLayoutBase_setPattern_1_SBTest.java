package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.ConverterSupplier;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SBTest {

    // Concrete subclass that implements the required abstract method
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Map<String, ConverterSupplier> getDefaultConverterSupplierMap() {
            // The layout is not used for conversion in this test, so an empty map is sufficient
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetPattern() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Verify that a non‑null pattern is stored correctly
        String pattern = "%msg%newline";
        layout.setPattern(pattern);
        assertEquals("Pattern should be stored exactly as supplied", pattern, layout.getPattern());

        // Verify that setting a null pattern results in a null field
        layout.setPattern(null);
        assertNull("Pattern should be null after setting null", layout.getPattern());
    }
}
