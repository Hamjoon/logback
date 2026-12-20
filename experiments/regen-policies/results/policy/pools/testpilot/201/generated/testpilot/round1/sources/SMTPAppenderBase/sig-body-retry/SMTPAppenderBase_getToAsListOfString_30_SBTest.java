package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link SMTPAppenderBase#getToAsListOfString()}.
 */
public class SMTPAppenderBase_getToAsListOfString_30_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getToAsListOfString()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected String makeSubject(Object eventObject) {
            return "test-subject";
        }

        // The abstract factory methods required by SMTPAppenderBase.
        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String address) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(address);
            pl.start();
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewCcPatternLayout(String address) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(address);
            pl.start();
            return pl;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewBccPatternLayout(String address) {
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(address);
            pl.start();
            return pl;
        }
    }

    @Test
    public void testGetToAsListOfString() {
        // Arrange: create the appender and add a few "to" addresses via the public API.
        TestSMTPAppender appender = new TestSMTPAppender();

        // The addTo method creates a PatternLayoutBase for each address and stores it
        // in the internal toPatternLayoutList.
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.org");
        appender.addTo("carol@example.net");

        // Act: retrieve the list of address strings.
        List<String> toList = appender.getToAsListOfString();

        // Assert: the list should contain exactly the patterns we added, in order.
        assertNotNull("Returned list must not be null", toList);
        assertEquals("List size should match number of added addresses", 3, toList.size());
        assertThat("List content should match the added patterns in order",
                toList, Matchers.contains(
                        "alice@example.com",
                        "bob@example.org",
                        "carol@example.net"));
    }
}
