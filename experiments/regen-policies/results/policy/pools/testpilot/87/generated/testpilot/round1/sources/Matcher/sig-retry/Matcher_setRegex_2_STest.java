package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link Matcher#setRegex(String)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>the supplied regular expression is stored</li>
 *   <li>the compiled {@code Pattern} is used by {@link Matcher#matches(Object)}</li>
 *   <li>setting a {@code null} regex disables matching</li>
 * </ul>
 */
public class Matcher_setRegex_2_STest {

    @Test
    public void testSetRegex() {
        // Matcher is abstract – create a minimal concrete instance.
        Matcher matcher = new Matcher() {
            // No additional behaviour required for this test.
        };

        // Provide a dummy context (required by ContextAwareBase, though not used here).
        Context dummyContext = new ContextBase();
        matcher.setContext(dummyContext);

        // 1. Set a valid regex and verify matching behaviour.
        matcher.setRegex("\\d+");               // one or more digits
        assertTrue("Pattern should match digits", matcher.matches("12345"));
        assertFalse("Pattern should not match letters", matcher.matches("abc"));

        // 2. Change the regex to a different pattern and verify the new behaviour.
        matcher.setRegex("[a-z]{3}");           // exactly three lower‑case letters
        assertTrue("Pattern should match three letters", matcher.matches("xyz"));
        assertFalse("Pattern should not match digits", matcher.matches("123"));

        // 3. Set the regex to {@code null} – matcher should no longer accept any input.
        matcher.setRegex(null);
        assertFalse("Matcher with null regex must reject any string", matcher.matches("anything"));
    }
}
