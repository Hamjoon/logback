package ch.qos.logback.core.boolex;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import ch.qos.logback.core.Context;

import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCanonEq(boolean)}.
 */
public class Matcher_setCanonEq_8_STest {

    @Test
    public void testSetCanonEq() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a Matcher instance with a simple pattern.
        // -----------------------------------------------------------------
        Matcher matcher = new Matcher();

        // Matcher extends ContextAwareBase, so we need to give it a (mocked) Context.
        Context mockContext = Mockito.mock(Context.class);
        matcher.setContext(mockContext);

        // The Matcher class in the version used for the kata does not expose a
        // public setter for the pattern.  We therefore set the private field
        // directly via reflection.
        Field patternField = Matcher.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(matcher, "abc");          // literal pattern, no regex meta‑chars

        // -----------------------------------------------------------------
        // 1) canonEq = false  → case‑sensitive matching
        // -----------------------------------------------------------------
        matcher.setCanonEq(false);
        matcher.start();                     // (re)compile the pattern
        assertTrue("Exact case should match", matcher.matches("abc"));
        assertFalse("Different case should NOT match", matcher.matches("ABC"));

        // Verify the private field actually holds the value we set.
        Field canonEqField = Matcher.class.getDeclaredField("canonEq");
        canonEqField.setAccessible(true);
        assertFalse("Internal canonEq flag should be false", (boolean) canonEqField.get(matcher));

        // -----------------------------------------------------------------
        // 2) canonEq = true  → case‑insensitive matching
        // -----------------------------------------------------------------
        matcher.stop();                      // stop before re‑configuring
        matcher.setCanonEq(true);
        matcher.start();                     // re‑compile with the new flag

        // The internal flag must now be true.
        assertTrue("Internal canonEq flag should be true", (boolean) canonEqField.get(matcher));

        // Matching should now be case‑insensitive.
        assertTrue("Case‑insensitive match should succeed", matcher.matches("ABC"));
        assertTrue("Original case should still match", matcher.matches("abc"));
    }
}
