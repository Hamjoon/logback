package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setName_14_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract Matcher class
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        String expectedName = "myTestMatcher";

        // Invoke the method under test
        matcher.setName(expectedName);

        // Verify that the name was correctly stored
        assertEquals("Matcher#setName should store the supplied name",
                     expectedName, matcher.getName());
    }
}
