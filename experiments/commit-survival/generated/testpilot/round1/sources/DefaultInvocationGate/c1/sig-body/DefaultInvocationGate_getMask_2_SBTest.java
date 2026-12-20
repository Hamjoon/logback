package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DefaultInvocationGate_getMask_2_SBTest {

    @Test
    public void testGetMask() {
        // Create a new gate instance
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Verify the default mask (should be 0L)
        assertEquals("Default mask should be 0", 0L, gate.getMask());

        // Define a test mask value
        long expectedMask = 0xFFFFFFFFL;

        // Try to set the mask using a public setter if it exists,
        // otherwise fall back to reflection on the private field.
        try {
            // Attempt to call a public/protected setMask(long) method
            java.lang.reflect.Method setMaskMethod = DefaultInvocationGate.class.getDeclaredMethod("setMask", long.class);
            setMaskMethod.setAccessible(true);
            setMaskMethod.invoke(gate, expectedMask);
        } catch (NoSuchMethodException e) {
            // No setter – set the private field directly
            try {
                java.lang.reflect.Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
                maskField.setAccessible(true);
                maskField.setLong(gate, expectedMask);
            } catch (Exception ex) {
                fail("Unable to set mask via reflection: " + ex);
            }
        } catch (Exception e) {
            fail("Exception while invoking setMask: " + e);
        }

        // Verify that getMask returns the value we set
        assertEquals("Mask after setting should match expected value", expectedMask, gate.getMask());
    }
}
