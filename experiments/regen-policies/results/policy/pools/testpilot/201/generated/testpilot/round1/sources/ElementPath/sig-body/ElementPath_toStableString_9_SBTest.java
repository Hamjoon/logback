package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toStableString_9_SBTest {

    @Test
    public void testToStableString() {
        // Subclass ElementPath to expose the protected toStableString() method
        class TestableElementPath extends ElementPath {
            public String stableString() {
                return super.toStableString();
            }
        }

        TestableElementPath path = new TestableElementPath();

        // Verify behavior for an empty path
        assertEquals("Stable string of an empty ElementPath should be empty", "", path.stableString());

        // Build a path with several elements
        path.push("root");
        path.push("child");
        path.push("leaf");

        // Verify the stable string representation
        assertEquals("Stable string should concatenate elements in brackets",
                "[root][child][leaf]", path.stableString());
    }
}
