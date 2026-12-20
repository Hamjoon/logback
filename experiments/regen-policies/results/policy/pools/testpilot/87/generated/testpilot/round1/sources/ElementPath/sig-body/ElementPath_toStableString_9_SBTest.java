package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toStableString_9_SBTest {

    @Test
    public void testToStableString() {
        // Normal case with several elements
        ElementPath path = new ElementPath("a", "b", "c");
        String stable = path.toStableString();
        assertEquals("[a][b][c]", stable);

        // Edge case: empty ElementPath should produce an empty string
        ElementPath emptyPath = new ElementPath();
        String emptyStable = emptyPath.toStableString();
        assertEquals("", emptyStable);
    }
}
