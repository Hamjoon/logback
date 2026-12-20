package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import static org.junit.Assert.*;
import org.slf4j.LoggerFactory;

/**
 * Test that verifies {@link Matcher#setRegex(String)} stores the pattern correctly,
 * that the matcher can be started, and that it evaluates {@link LoggingEvent}s
 * against the supplied regular expression.
 */
public class Matcher_setRegex_2_STest {

    @Test
    public void testSetRegex() {
        // Create a concrete (anonymous) instance of Matcher.
        Matcher matcher = new Matcher() {};

        // Set a valid regular expression.
        String regex = "^hello.*$";
        matcher.setRegex(regex);

        // Verify that the regex was stored unchanged.
        assertEquals("The regex should be stored unchanged", regex, matcher.getRegex());

        // Start the matcher (required before evaluation).
        matcher.start();
        assertTrue("Matcher should be started after calling start()", matcher.isStarted());

        // Build LoggingEvent instances whose formatted messages will be matched.
        LoggingEvent matchingEvent = new LoggingEvent(
                Matcher_setRegex_2_STest.class.getName(),
                (Logger) LoggerFactory.getLogger(Matcher_setRegex_2_STest.class),
                Level.INFO,
                "hello world",
                null,
                null);

        LoggingEvent nonMatchingEvent = new LoggingEvent(
                Matcher_setRegex_2_STest.class.getName(),
                (Logger) LoggerFactory.getLogger(Matcher_setRegex_2_STest.class),
                Level.INFO,
                "goodbye",
                null,
                null);

        // Evaluate the events against the regex.
        assertTrue("String 'hello world' should match the regex", matcher.evaluate(matchingEvent));
        assertFalse("String 'goodbye' should not match the regex", matcher.evaluate(nonMatchingEvent));
    }
}
