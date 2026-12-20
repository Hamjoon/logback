package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#addTo(String)}.
 */
public class SMTPAppenderBase_addTo_29_STest {

    /**
     * Verifies that {@code addTo} correctly parses a single address,
     * a comma‑ and whitespace‑separated list of addresses and ignores a {@code null}
     * argument. The internal {@code to} list is examined via reflection because it
     * is package‑private in {@code SMTPAppenderBase}.
     */
    @Test
    public void testAddTo() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for this test
            }

            // The abstract method required by SMTPAppenderBase.
            @Override
            protected PatternLayout makeNewToPatternLayout(String to) {
                // For the purpose of this test the layout is not used,
                // so we can safely return null.
                return null;
            }
        };

        // Helper to fetch the internal "to" list via reflection.
        Field toField = SMTPAppenderBase.class.getDeclaredField("to");
        toField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> toList = (List<String>) toField.get(appender);

        // 1. Adding a single address.
        appender.addTo("alice@example.com");
        assertThat(toList, Matchers.contains("alice@example.com"));

        // 2. Adding a mixed comma/space separated string.
        appender.addTo("bob@example.com,  carol@example.com   dave@example.com");
        // The list should now contain the previous entry plus the three new ones,
        // in the order they were parsed.
        assertThat(toList, Matchers.contains(
                "alice@example.com",
                "bob@example.com",
                "carol@example.com",
                "dave@example.com"
        ));

        // 3. Adding a null value must leave the list unchanged.
        int sizeBefore = toList.size();
        appender.addTo(null);
        assertEquals("List size should remain unchanged when null is added", sizeBefore, toList.size());
        // Ensure the content is still the same.
        assertThat(toList, Matchers.contains(
                "alice@example.com",
                "bob@example.com",
                "carol@example.com",
                "dave@example.com"
        ));
    }
}
