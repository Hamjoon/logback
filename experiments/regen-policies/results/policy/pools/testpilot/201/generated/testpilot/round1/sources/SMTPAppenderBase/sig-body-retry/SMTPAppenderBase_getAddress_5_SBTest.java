package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.mail.internet.InternetAddress;

/**
 * Tests for {@link SMTPAppenderBase#getAddress(String)}.
 */
public class SMTPAppenderBase_getAddress_5_SBTest {

    /**
     * Concrete test implementation of {@link SMTPAppenderBase} that records the
     * last error message passed to {@code addError(...)} and provides a minimal
     * {@code makeNewToPatternLayout()} implementation required by the abstract
     * base class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private String lastErrorMessage;

        @Override
        protected void append(Object eventObject) {
            // no‑op for this test
        }

        @Override
        public void start() {
            // no‑op for this test
        }

        @Override
        public void stop() {
            // no‑op for this test
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
            super.addError(msg, ex);
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout() {
            PatternLayout layout = new PatternLayout();
            layout.setPattern("%msg");
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    /**
     * Verifies that a well‑formed address is parsed into a non‑null {@link InternetAddress}
     * and that a malformed address results in {@code null} while an error is recorded.
     */
    @Test
    public void testGetAddress() {
        // --------------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract class that
        // records the last error message passed to addError(...).
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // --------------------------------------------------------------------
        // Act & Assert – valid address
        // --------------------------------------------------------------------
        String valid = "test@example.com";
        InternetAddress validResult = appender.getAddress(valid);
        assertNotNull("A valid address should not return null", validResult);
        assertEquals("The parsed address should match the input", valid, validResult.getAddress());

        // --------------------------------------------------------------------
        // Act & Assert – invalid address
        // --------------------------------------------------------------------
        String invalid = "invalid@@example.com";
        InternetAddress invalidResult = appender.getAddress(invalid);
        assertNull("An invalid address should return null", invalidResult);
        assertThat("addError should have been called with a message containing the bad address",
                appender.getLastErrorMessage(),
                containsString("Could not parse address [" + invalid + "]"));
    }
}
