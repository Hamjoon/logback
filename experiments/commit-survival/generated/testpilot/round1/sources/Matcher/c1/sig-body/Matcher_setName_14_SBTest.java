package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setName(String)}.
 */
public class Matcher_setName_14_SBTest {

    @Test
    public void testSetName() {
        // Create a minimal concrete Matcher instance.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object event) {
                // No real matching logic needed for this test.
                return false;
            }
        };

        String expectedName = "myTestMatcher";

        // Invoke the method under test.
        matcher.setName(expectedName);

        // Verify that the internal 'name' field was updated.
        try {
            Field nameField = Matcher.class.getDeclaredField("name");
            nameField.setAccessible(true);
            Object actual = nameField.get(matcher);
            assertEquals("Matcher name should be set correctly", expectedName, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access Matcher.name field via reflection: " + e);
        }
    }
}
