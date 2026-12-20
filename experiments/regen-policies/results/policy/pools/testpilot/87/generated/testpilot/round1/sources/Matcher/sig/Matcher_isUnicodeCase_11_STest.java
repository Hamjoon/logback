package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Matcher#isUnicodeCase()}.
 */
public class Matcher_isUnicodeCase_11_STest {

    @Test
    public void testIsUnicodeCase() {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Irrelevant for this test.
                return false;
            }
        };

        // By default the unicodeCase flag should be false.
        assertFalse("Unicode case should be disabled by default", matcher.isUnicodeCase());

        // Enable unicode case and verify the getter reflects the change.
        matcher.setUnicodeCase(true);
        assertTrue("Unicode case should be enabled after setUnicodeCase(true)", matcher.isUnicodeCase());

        // Disable again and verify.
        matcher.setUnicodeCase(false);
        assertFalse("Unicode case should be disabled after setUnicodeCase(false)", matcher.isUnicodeCase());
    }
}
