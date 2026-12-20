package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_SBTest {

    @Test
    public void testToString() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // The toString() implementation should delegate to toStableString()
        assertEquals("Empty path should have identical toString and toStableString",
                path.toStableString(), path.toString());

        // Add a couple of elements and verify the contract again
        path.push("configuration");
        path.push("appender");
        assertEquals("After pushes, toString should equal toStableString",
                path.toStableString(), path.toString());

        // Remove the last element and verify once more
        path.pop();
        assertEquals("After pop, toString should still equal toStableString",
                path.toStableString(), path.toString());
    }
}
