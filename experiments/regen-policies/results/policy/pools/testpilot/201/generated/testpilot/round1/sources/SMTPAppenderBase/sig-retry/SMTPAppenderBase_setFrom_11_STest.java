package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#setFrom(String)}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)} (in
 * addition to the {@code makeSubject} and {@code makeBody} methods that were
 * already overridden).  The anonymous subclass now provides a minimal stub
 * implementation for the missing abstract method, allowing the test to compile
 * and run successfully.
 */
public class SMTPAppenderBase_setFrom_11_STest {

    @Test
    public void testSetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object eventObject) {
                return "subject";
            }

            @Override
            protected String makeBody(Object eventObject) {
                return "body";
            }

            // The abstract method required by SMTPAppenderBase.
            // For the purpose of this test we can safely return null because
            // the method is never invoked.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // Initially the 'from' field should be null
        assertNull(appender.getFrom());

        // Set a normal e‑mail address with surrounding whitespace
        String rawAddress = "  user@example.com  ";
        appender.setFrom(rawAddress);

        // The address should be stored trimmed
        assertEquals("user@example.com", appender.getFrom());

        // Setting the address to null should clear the field
        appender.setFrom(null);
        assertNull(appender.getFrom());
    }
}
