package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.ParserException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link HTMLLayoutBase#start()} method.
 * The test covers the successful compilation of a valid pattern
 * and the error handling when an invalid pattern is supplied.
 */
public class HTMLLayoutBase_start_5_SBTest {

    /**
     * Concrete implementation of {@link HTMLLayoutBase} required for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<String> {

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        /**
         * Provide an empty converter map – the default converters are not needed for this test.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @Test
    public void testStart() {
        // ---------- SUCCESS CASE ----------
        TestHTMLLayout successLayout = new TestHTMLLayout();
        // a mock Context is sufficient – the layout does not use it directly in start()
        successLayout.setContext(Mockito.mock(Context.class));
        // a simple, valid pattern
        successLayout.setPattern("%msg");
        successLayout.start();
        // the layout should be marked as started
        assertTrue("Layout should be started with a valid pattern", successLayout.isStarted());

        // ---------- FAILURE CASE ----------
        // use a spy so we can verify that addError is invoked
        TestHTMLLayout failureLayout = Mockito.spy(new TestHTMLLayout());
        failureLayout.setContext(Mockito.mock(Context.class));
        // an invalid pattern that triggers a ParserException
        failureLayout.setPattern("%nonExistingConverter");
        failureLayout.start();
        // the layout must not be marked as started
        assertFalse("Layout must not be started when pattern is invalid", failureLayout.isStarted());
        // verify that an error was recorded
        Mockito.verify(failureLayout).addError(
                Mockito.eq("Incorrect pattern found"),
                Mockito.any(ParserException.class));
    }
}
