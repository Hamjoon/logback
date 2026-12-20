package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_SBTest {

    @Test
    public void testToString() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the stable string should be empty (or just root depending on implementation)
        String initialStable = path.toStableString();
        assertEquals("Initial toString must match toStableString", initialStable, path.toString());

        // Push a few element names onto the path
        path.push("configuration");
        path.push("appender");
        path.push("encoder");

        // The toString() must delegate to toStableString()
        String afterPushStable = path.toStableString();
        assertEquals("toString must equal toStableString after pushes", afterPushStable, path.toString());

        // Call toString() again to ensure it is idempotent and does not modify internal state
        String secondCall = path.toString();
        assertEquals("Second call toString must return the same value", afterPushStable, secondCall);

        // Pop one element and verify the contract again
        path.pop();
        String afterPopStable = path.toStableString();
        assertEquals("toString must equal toStableString after a pop", afterPopStable, path.toString());

        // Finally, clear the path completely and verify again
        while (true) {
            try {
                path.pop();
            } catch (Exception e) {
                // pop() throws an exception (or does nothing) when the path is empty; break out
                break;
            }
        }
        String finalStable = path.toStableString();
        assertEquals("toString must equal toStableString when path is empty", finalStable, path.toString());
    }
}
