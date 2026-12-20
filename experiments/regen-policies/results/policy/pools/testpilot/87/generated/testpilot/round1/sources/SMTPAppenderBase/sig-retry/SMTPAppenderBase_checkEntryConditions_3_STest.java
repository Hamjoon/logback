package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_STest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} that records error messages.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        private final List<String> errors = new ArrayList<>();

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public void start() {
            // no‑op – not needed for this test
        }

        @Override
        public void stop() {
            // no‑op – not needed for this test
        }

        /** make the method public so it can be overridden without reducing visibility */
        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        /** expose the protected {@code to} field that the base class does not expose via a setter */
        @Override
        public void setTo(String to) {
            this.to = to;
        }

        /** required abstract method from {@link SMTPAppenderBase} */
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
            PatternLayoutBase<Object> pl = new PatternLayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }

                @Override
                public String getPresentationHeader() {
                    return null;
                }

                @Override
                public String getPresentationFooter() {
                    return null;
                }

                @Override
                protected Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
            };
            pl.setPattern(pattern);
            return pl;
        }

        List<String> getErrors() {
            return errors;
        }
    }

    @Test
    public void testCheckEntryConditions() {
        // -----------------------------------------------------------------
        // 1. All required properties are supplied – should succeed.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST");
        appender.setSMTPHost("localhost");
        appender.setFrom("sender@example.com");
        appender.setTo("receiver@example.com");
        appender.setSubject("Test subject");

        // a very small layout implementation
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public String getPresentationHeader() {
                return null;
            }

            @Override
            public String getPresentationFooter() {
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        };
        appender.setLayout(layout);

        assertTrue("checkEntryConditions should return true when all fields are set",
                appender.checkEntryConditions());
        assertTrue("No errors should be recorded when conditions are satisfied",
                appender.getErrors().isEmpty());

        // -----------------------------------------------------------------
        // 2. Omit the 'from' address – should fail and record an error.
        // -----------------------------------------------------------------
        appender.setFrom(null);
        appender.getErrors().clear();

        assertFalse("checkEntryConditions should return false when 'from' is missing",
                appender.checkEntryConditions());

        assertThat("An appropriate error message for missing 'from' should be recorded",
                appender.getErrors().get(0), Matchers.containsString("No from address"));
    }
}
