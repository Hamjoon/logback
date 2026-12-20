package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toStableString_9_STest {

    @Test
    public void testToStableString() {
        // Create a fresh ElementPath and populate it with two elements.
        ElementPath path = new ElementPath();
        path.addElement("first");
        path.addElement("second");

        // The stable string should reflect the current elements.
        String stableBefore = path.toStableString();
        assertEquals("/first/second", stableBefore);

        // Modify the path after the first call to toStableString.
        path.addElement("third");

        // The stable string must remain unchanged because it is cached.
        String stableAfter = path.toStableString();
        assertEquals(stableBefore, stableAfter);
    }
}
