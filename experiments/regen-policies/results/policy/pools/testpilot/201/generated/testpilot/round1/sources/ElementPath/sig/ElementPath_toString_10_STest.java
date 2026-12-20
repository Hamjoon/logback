package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;

/**
 * Tests for {@link ElementPath#toString()}.
 */
public class ElementPath_toString_10_STest {

    @Test
    public void testToString() {
        // Create a fresh ElementPath and build a simple hierarchy a/b/c
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        path.push("c");

        // The string representation should contain the three elements separated by '/'
        // Logback may or may not prepend a leading '/', so we accept both forms.
        assertThat("Path after pushes a/b/c", path.toString(),
                matchesPattern("^/?a/b/c$"));

        // Remove the last element and verify the representation updates accordingly.
        path.pop();
        assertThat("Path after pop should be a/b", path.toString(),
                matchesPattern("^/?a/b$"));

        // Pop again to leave only the root element.
        path.pop();
        assertThat("Path after second pop should be a", path.toString(),
                matchesPattern("^/?a$"));

        // Finally, pop the last element – the path should become empty (empty string).
        path.pop();
        assertThat("Path after removing all elements should be empty", path.toString(),
                matchesPattern("^/?$"));
    }
}
