package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ElementPath#push(String)}.
 */
public class ElementPath_push_4_STest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance.
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty.
        assertThat(elementPath.toString(), Matchers.is(""));

        // Push first element and verify state.
        elementPath.push("configuration");
        assertThat(elementPath.toString(), Matchers.is("configuration"));

        // Push second element and verify concatenated path.
        elementPath.push("appender");
        assertThat(elementPath.toString(), Matchers.is("configuration/appender"));

        // Verify that pushing a null element throws IllegalArgumentException.
        try {
            elementPath.push(null);
            fail("Expected IllegalArgumentException when pushing null");
        } catch (IllegalArgumentException e) {
            // Expected exception – test passes.
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
