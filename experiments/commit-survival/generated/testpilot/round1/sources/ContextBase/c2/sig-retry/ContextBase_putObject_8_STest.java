package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class ContextBase_putObject_8_STest {

    private ContextBase context;

    @Before
    public void setUp() {
        // Initialise the ContextBase and start its lifecycle.
        // Starting the context ensures that the internal object map is created,
        // preventing a NullPointerException when putObject is invoked.
        context = new ContextBase();
        context.start();
    }

    @After
    public void tearDown() {
        // Clean up the context after each test.
        if (context != null) {
            context.stop();
        }
    }

    @Test
    public void testPutObject() {
        // 1. Put a new object and verify it can be retrieved.
        String key = "myKey";
        String firstValue = "firstValue";
        context.putObject(key, firstValue);
        assertEquals("The value retrieved should match the one that was put.", firstValue, context.getObject(key));

        // 2. Overwrite the existing key with a new value and verify the update.
        String secondValue = "secondValue";
        context.putObject(key, secondValue);
        assertEquals("The value should be updated to the new one.", secondValue, context.getObject(key));

        // 3. Remove the key by putting a null value and verify it is no longer present.
        context.putObject(key, null);
        assertNull("Putting a null should remove the key from the context.", context.getObject(key));

        // 4. Ensure that unrelated keys are unaffected.
        String otherKey = "otherKey";
        String otherValue = "otherValue";
        context.putObject(otherKey, otherValue);
        assertEquals("Unrelated key should retain its value.", otherValue, context.getObject(otherKey));
    }
}
