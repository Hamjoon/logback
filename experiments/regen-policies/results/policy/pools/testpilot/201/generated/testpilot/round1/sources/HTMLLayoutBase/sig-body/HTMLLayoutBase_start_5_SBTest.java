package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBTest {

    /**
     * Verify that {@link HTMLLayoutBase#start()} correctly marks the layout as started
     * when the pattern can be parsed and leaves it not‑started when the pattern is
     * invalid.
     */
    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // 1) Valid pattern – layout must become started
        // --------------------------------------------------------------------
        TestHTMLLayout validLayout = new TestHTMLLayout();
        Context ctx = Mockito.mock(Context.class);
        validLayout.setContext(ctx);
        validLayout.setPattern("%msg");          // a known conversion word
        validLayout.start();

        assertTrue("Layout should be started for a valid pattern", validLayout.isStarted());

        // --------------------------------------------------------------------
        // 2) Invalid pattern – layout must stay not started
        // --------------------------------------------------------------------
        TestHTMLLayout invalidLayout = new TestHTMLLayout();
        invalidLayout.setContext(ctx);
        invalidLayout.setPattern("%unknownConversion"); // unknown word triggers ScanException
        invalidLayout.start();

        assertFalse("Layout must NOT be started for an invalid pattern", invalidLayout.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     * Only the abstract methods are implemented with trivial values.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getHeader() {
            return "<html>";
        }

        @Override
        public String getFooter() {
            return "</html>";
        }

        @Override
        public String getContentType() {
            return "text/html";
        }

        @Override
        public String getPattern() {
            // HTMLLayoutBase already stores the pattern; delegate to the super‑class getter.
            return super.getPattern();
        }
    }
}
