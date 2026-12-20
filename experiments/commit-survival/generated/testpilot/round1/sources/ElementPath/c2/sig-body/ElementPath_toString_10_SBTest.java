package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_SBTest {

    @Test
    public void testToString() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Empty path – toString should be the same as toStableString (both empty)
        assertEquals("Empty path should produce empty string", "", path.toString());
        assertEquals("Empty path should match toStableString", path.toStableString(), path.toString());

        // Build a hierarchical path
        path.push("configuration");
        path.push("appender");
        path.push("encoder");

        // Verify that toString delegates to toStableString
        String stableString = path.toStableString();
        assertEquals("toString must return the stable string representation", stableString, path.toString());

        // The stable string for the current hierarchy should be "configuration/appender/encoder"
        // (the exact format is defined by ElementPath; we rely on toStableString for the expected value)
        assertEquals("Stable string should reflect the pushed elements", "configuration/appender/encoder", stableString);

        // Remove the last element and verify again
        path.pop();
        stableString = path.toStableString();
        assertEquals("After pop, toString must still delegate to toStableString", stableString, path.toString());
        assertEquals("Stable string after pop should be \"configuration/appender\"", "configuration/appender", stableString);
    }
}
