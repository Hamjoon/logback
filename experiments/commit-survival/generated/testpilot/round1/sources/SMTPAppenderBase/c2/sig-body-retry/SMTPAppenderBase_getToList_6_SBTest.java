package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link SMTPAppenderBase#getToList()}.
 */
public class SMTPAppenderBase_getToList_6_SBTest {

    @Test
    public void testGetToList() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op for testing
            }

            // The abstract factory methods required by SMTPAppenderBase
            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                PatternLayout<Object> pl = new PatternLayout<>();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewCcPatternLayout(String pattern) {
                PatternLayout<Object> pl = new PatternLayout<>();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewBccPatternLayout(String pattern) {
                PatternLayout<Object> pl = new PatternLayout<>();
                pl.setPattern(pattern);
                return pl;
            }
        };

        // Populate the "to" list using the public API
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.org");

        // Retrieve the list via the method under test
        List<PatternLayoutBase<Object>> toList = appender.getToList();

        // Verify the list is not null and contains the expected entries
        assertNotNull("The to‑list should not be null", toList);
        assertEquals("The to‑list should contain exactly 2 entries", 2, toList.size());

        // Each entry should hold the pattern that was supplied via addTo()
        assertEquals("alice@example.com", toList.get(0).getPattern());
        assertEquals("bob@example.org", toList.get(1).getPattern());
    }
}
