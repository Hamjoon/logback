package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class DefaultShutdownHook_setDelay_2_SBTest {

    @Test
    public void testSetDelay() throws Exception {
        // Create the object under test
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // Use a mock Duration to verify that the exact reference is stored
        Duration mockDelay = Mockito.mock(Duration.class);
        hook.setDelay(mockDelay);

        // Access the private 'delay' field via reflection
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        Object storedDelay = delayField.get(hook);

        // The stored delay should be the same instance we passed in
        assertSame("The delay field should reference the Duration passed to setDelay", mockDelay, storedDelay);

        // Also verify that setting a null value works as expected
        hook.setDelay(null);
        Object storedNull = delayField.get(hook);
        assertSame("The delay field should be null after setting null", null, storedNull);
    }
}
