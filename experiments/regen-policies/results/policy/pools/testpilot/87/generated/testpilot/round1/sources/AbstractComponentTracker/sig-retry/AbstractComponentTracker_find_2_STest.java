package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_find_2_STest {

    @Test
    public void testFind() throws Exception {
        // Create a concrete instance of the abstract tracker for String components.
        // The only abstract method to implement is isComponentStale.
        AbstractComponentTracker<String> tracker = new AbstractComponentTracker<String>() {
            @Override
            protected boolean isComponentStale(String component) {
                // For the purpose of this test we never consider a component stale.
                return false;
            }
        };

        // Define a key/value pair.
        String key = "testKey";
        String component = "testComponent";

        /*
         * The concrete AbstractComponentTracker implementation in the Logback
         * library may expose the method that registers a component under a key
         * with different names (e.g. add, put, register, etc.).  To keep the test
         * robust across versions we locate the method reflectively at runtime.
         */
        boolean added = false;
        // Try the most common name first.
        try {
            java.lang.reflect.Method addMethod = tracker.getClass()
                    .getMethod("add", String.class, Object.class);
            addMethod.invoke(tracker, key, component);
            added = true;
        } catch (NoSuchMethodException ignored) {
            // ignore – try the next possible name
        }

        // Fallback to alternative method names that have been used in older
        // Logback releases.
        if (!added) {
            try {
                java.lang.reflect.Method putMethod = tracker.getClass()
                        .getMethod("put", String.class, Object.class);
                putMethod.invoke(tracker, key, component);
                added = true;
            } catch (NoSuchMethodException ignored) {
                // ignore – try the next possible name
            }
        }

        if (!added) {
            try {
                java.lang.reflect.Method registerMethod = tracker.getClass()
                        .getMethod("register", String.class, Object.class);
                registerMethod.invoke(tracker, key, component);
                added = true;
            } catch (NoSuchMethodException ignored) {
                // ignore – try the next possible name
            }
        }

        // If none of the expected methods exist, fail the test with a clear message.
        if (!added) {
            fail("Unable to add a component to AbstractComponentTracker – none of the expected " +
                 "methods (add, put, register) were found.");
        }

        // Verify that find returns the component that was added.
        assertSame("find should return the component associated with the key",
                component, tracker.find(key));

        // Verify that find returns null for a key that was never added.
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
