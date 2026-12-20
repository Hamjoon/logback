package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementPath#push(String)}.
 */
public class ElementPath_push_4_STest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance.
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty and depth zero.
        assertThat(elementPath.getDepth(), Matchers.is(0));
        assertThat(elementPath.getPath(), Matchers.is(""));

        // Push first element and verify state.
        elementPath.push("configuration");
        assertThat(elementPath.getDepth(), Matchers.is(1));
        assertThat(elementPath.getPath(), Matchers.is("configuration"));

        // Push second element and verify concatenated path and depth.
        elementPath.push("appender");
        assertThat(elementPath.getDepth(), Matchers.is(2));
        assertThat(elementPath.getPath(), Matchers.is("configuration/appender"));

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
