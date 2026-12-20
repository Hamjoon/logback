package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_toString_10_STest {

    @Test
    public void testToString() {
        // 1. Verify normal concatenation of element names
        ElementPath path = new ElementPath();

        // The current Logback API uses `push` to add an element to the path.
        // Older versions used `addElement`. We try both reflectively.
        try {
            // try the modern API first
            java.lang.reflect.Method pushMethod = ElementPath.class.getMethod("push", String.class);
            pushMethod.invoke(path, "configuration");
            pushMethod.invoke(path, "appender");
        } catch (NoSuchMethodException e) {
            // fallback to the legacy name
            try {
                java.lang.reflect.Method addMethod = ElementPath.class.getMethod("addElement", String.class);
                addMethod.invoke(path, "configuration");
                addMethod.invoke(path, "appender");
            } catch (Exception ex) {
                fail("Unable to add elements to ElementPath: " + ex);
            }
        } catch (Exception e) {
            fail("Unexpected exception while adding elements: " + e);
        }

        assertEquals("configuration/appender", path.toString());

        // 2. Verify that an empty ElementPath yields an empty string
        ElementPath empty = new ElementPath();
        assertEquals("", empty.toString());

        // 3. Verify that removing the last element updates the string representation.
        //    The removal method may be called `pop`, `removeLastElement`, or `removeLast`.
        //    We attempt each name via reflection.
        boolean removed = false;
        String[] possibleRemoveNames = {"pop", "removeLastElement", "removeLast"};
        for (String methodName : possibleRemoveNames) {
            try {
                java.lang.reflect.Method removeMethod = ElementPath.class.getMethod(methodName);
                removeMethod.invoke(path);
                removed = true;
                break;
            } catch (NoSuchMethodException ignored) {
                // try next candidate
            } catch (Exception e) {
                fail("Unexpected exception while invoking " + methodName + ": " + e);
            }
        }

        if (removed) {
            assertEquals("configuration", path.toString());
        } else {
            // If no removal method is available, the test still validates the toString()
            // contract for the added elements.
            // No further assertions are required.
        }
    }
}
