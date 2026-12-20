package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.util.List;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToAsListOfString_30_STest {

    @Test
    public void testGetToAsListOfString() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple PatternLayout implementation – the pattern is not used in this test
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                // The context is optional for this test; we can leave it null
                return pl;
            }

            // expose a public setter for the protected 'to' field
            public void setTo(String to) {
                this.to = to;
            }
        };

        // 1. When the "to" property is never set, the method should return an empty list
        List<String> emptyResult = appender.getToAsListOfString();
        assertNotNull("Result should never be null", emptyResult);
        assertTrue("Result should be empty when 'to' is not set", emptyResult.isEmpty());

        // 2. Set a comma‑separated list with irregular spacing
        appender.setTo("alice@example.com,  bob@example.com ,carol@example.com  ,   dave@example.com");
        List<String> actual = appender.getToAsListOfString();

        // Expected list – each address trimmed, order preserved
        List<String> expected = Arrays.asList(
                "alice@example.com",
                "bob@example.com",
                "carol@example.com",
                "dave@example.com"
        );

        assertEquals("Parsed list size should match", expected.size(), actual.size());
        assertEquals("Parsed list content should match expected order and values", expected, actual);
    }
}
