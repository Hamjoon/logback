package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher instance (Matcher is abstract)
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                return false;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before being set", matcher.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myMatcher";
        matcher.setName(firstName);
        assertEquals("Name should match the value set", firstName, matcher.getName());

        // Set the name to null and verify the field is cleared
        matcher.setName(null);
        assertNull("Name should be null after setting null", matcher.getName());
    }
}
