package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SMTPAppenderBase_addTo_29_STest {

    @Test
    public void testAddTo() throws Exception {
        // Create a minimal concrete instance of the abstract class
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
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
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal implementation sufficient for the test.
                // The layout is not used by the addTo() method, so a simple
                // PatternLayout that is started is enough.
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.setContext(getContext());
                pl.start();
                return pl;
            }
        };

        // Access the protected 'to' list via reflection
        Field toField = SMTPAppenderBase.class.getDeclaredField("to");
        toField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> toList = (List<String>) toField.get(appender);

        // Initially the list must be empty
        assertTrue(toList.isEmpty());

        // Adding a null value must not change the list
        appender.addTo(null);
        assertTrue(toList.isEmpty());

        // Add a mixed string with commas, spaces and tabs
        String mixed = "alice@example.com,   bob@example.com\tcarol@example.com  ,dave@example.com";
        appender.addTo(mixed);

        // Verify that the addresses have been split correctly and trimmed
        assertThat(toList, contains(
                "alice@example.com",
                "bob@example.com",
                "carol@example.com",
                "dave@example.com"
        ));

        // Adding another address should append to the existing list
        appender.addTo("eve@example.com");
        assertThat(toList, hasSize(5));
        assertThat(toList, contains(
                "alice@example.com",
                "bob@example.com",
                "carol@example.com",
                "dave@example.com",
                "eve@example.com"
        ));
    }
}
