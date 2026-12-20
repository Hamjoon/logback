package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_SBTest {

    @Test
    public void testIsCaseSensitive() {
        // Create a concrete instance of the abstract Matcher class
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Dummy implementation – not relevant for this test
                return false;
            }
        };

        // Verify that the setter correctly influences the getter
        matcher.setCaseSensitive(true);
        assertTrue("Matcher should report case‑sensitive when set to true",
                matcher.isCaseSensitive());

        matcher.setCaseSensitive(false);
        assertFalse("Matcher should report not case‑sensitive when set to false",
                matcher.isCaseSensitive());
    }
}
