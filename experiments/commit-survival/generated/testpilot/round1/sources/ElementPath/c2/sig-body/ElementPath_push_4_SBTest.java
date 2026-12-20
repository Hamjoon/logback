package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ElementPath#push(String)}.
 */
public class ElementPath_push_4_SBTest {

    @Test
    public void testPush() {
        // Arrange: create a fresh ElementPath instance.
        ElementPath elementPath = new ElementPath();

        // Act: push a single element name.
        elementPath.push("myElement");

        // Assert: the internal part list should contain exactly the pushed element.
        assertThat("part list should contain the pushed element",
                elementPath.getPartList(),
                Matchers.contains("myElement"));

        // Assert: the string representation of the path should reflect the pushed element.
        // According to Logback's ElementPath implementation, the path starts with a '/'.
        assertEquals("Path string should be '/myElement' after one push",
                "/myElement",
                elementPath.getPath());

        // Act: push another element to verify cumulative behaviour.
        elementPath.push("child");

        // Assert: both elements should now be present in order.
        assertThat("part list should contain both elements in order",
                elementPath.getPartList(),
                Matchers.contains("myElement", "child"));

        // Assert: the path string should reflect the hierarchy.
        assertEquals("Path string should be '/myElement/child' after two pushes",
                "/myElement/child",
                elementPath.getPath());
    }
}
