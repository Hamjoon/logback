package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link PatternLayoutBase#setOutputPatternAsHeader(boolean)}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@link PatternLayoutBase} is abstract and requires an implementation of
 *       {@code getDefaultConverterMap()}.</li>
 *   <li>The {@code getHeader()} method is defined in {@link LayoutBase} as
 *       {@code protected} in the version used for the kata, so it is not
 *       directly accessible from the test.</li>
 * </ul>
 *
 * This fixed version provides a minimal concrete subclass that implements the
 * missing abstract method and exposes the header via a public accessor.
 */
public class PatternLayoutBase_setOutputPatternAsHeader_12_STest {

    /**
     * Concrete implementation of {@link PatternLayoutBase} required for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No real formatting needed for this test.
            return "";
        }

        /**
         * The abstract method from {@link PatternLayoutBase} that supplies the
         * default converter map. For the purpose of this test an empty map is
         * sufficient.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /**
         * Expose the protected {@code getHeader()} method from {@link LayoutBase}
         * so the test can assert on its value.
         */
        public String getHeaderValue() {
            return super.getHeader();
        }
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        // -----------------------------------------------------------------
        // Scenario 1: outputPatternAsHeader left at its default value (false)
        // -----------------------------------------------------------------
        TestPatternLayout layoutDefault = new TestPatternLayout();
        Context ctx1 = new ContextBase();
        layoutDefault.setContext(ctx1);
        layoutDefault.setPattern("%msg");
        layoutDefault.start();                     // start the layout
        assertNull("Header should be null when outputPatternAsHeader is false",
                layoutDefault.getHeaderValue());

        // ---------------------------------------------------------------
        // Scenario 2: outputPatternAsHeader explicitly set to true
        // ---------------------------------------------------------------
        TestPatternLayout layoutHeader = new TestPatternLayout();
        Context ctx2 = new ContextBase();
        layoutHeader.setContext(ctx2);
        layoutHeader.setPattern("%msg");
        layoutHeader.setOutputPatternAsHeader(true); // the method under test
        layoutHeader.start();                         // start the layout
        assertEquals("Header should equal the pattern when outputPatternAsHeader is true",
                "%msg", layoutHeader.getHeaderValue());
    }
}
