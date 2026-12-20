package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_addTo_29_SBTest {

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that allows us to inject a mock
     * {@link PatternLayoutBase} and capture the argument passed to {@code makeNewToPatternLayout}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final PatternLayoutBase<Object> mockLayout;
        private String capturedTo;

        TestSMTPAppender(PatternLayoutBase<Object> mockLayout) {
            this.mockLayout = mockLayout;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String to) {
            // capture the trimmed argument for later verification
            this.capturedTo = to;
            return mockLayout;
        }

        /** expose the protected list for assertions */
        List<PatternLayoutBase<Object>> getToPatternLayoutList() {
            return this.toPatternLayoutList;
        }

        /** expose the captured argument for assertions */
        String getCapturedTo() {
            return this.capturedTo;
        }
    }

    @Test
    public void testAddTo() {
        // --------------------------------------------------------------------
        // 1. Verify that null or empty strings cause IllegalArgumentException
        // --------------------------------------------------------------------
        TestSMTPAppender appenderForException = new TestSMTPAppender(Mockito.mock(PatternLayoutBase.class));
        try {
            appenderForException.addTo(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            appenderForException.addTo("");
            fail("Expected IllegalArgumentException for empty argument");
        } catch (IllegalArgumentException ignored) {
        }

        // --------------------------------------------------------------------
        // 2. Verify normal behaviour with a valid, whitespace‑padded address
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = (PatternLayoutBase<Object>) Mockito.mock(PatternLayoutBase.class);
        TestSMTPAppender appender = new TestSMTPAppender(mockLayout);

        // set a mock Context so we can verify that it is passed to the layout
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // invoke the method under test
        String rawTo = "   alice@example.com   ";
        appender.addTo(rawTo);

        // 2a. The argument passed to makeNewToPatternLayout must be trimmed
        assertEquals("alice@example.com", appender.getCapturedTo());

        // 2b. The layout must receive the same Context instance
        Mockito.verify(mockLayout).setContext(mockContext);

        // 2c. The layout must be started
        Mockito.verify(mockLayout).start();

        // 2d. The layout must be stored in the internal list
        List<PatternLayoutBase<Object>> list = appender.getToPatternLayoutList();
        assertNotNull("Internal toPatternLayoutList should not be null", list);
        assertEquals("Exactly one layout should have been added", 1, list.size());
        assertSame("The stored layout should be the mock layout", mockLayout, list.get(0));
    }
}
