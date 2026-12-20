package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultShutdownHook_setDelay_2_STest {

    @Test
    public void testSetDelay() throws Exception {
        // Arrange
        DefaultShutdownHook hook = new DefaultShutdownHook();
        Duration fiveSeconds = Duration.buildBySeconds(5);
        Duration tenSeconds = Duration.buildBySeconds(10);

        // Act – set a non‑null delay
        hook.setDelay(fiveSeconds);

        // Assert – internal field reflects the value we set
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        assertSame("Delay should be the same instance that was set", fiveSeconds, delayField.get(hook));

        // Act – change the delay to another non‑null value
        hook.setDelay(tenSeconds);
        assertSame("Delay should be updated to the new instance", tenSeconds, delayField.get(hook));

        // Act – set the delay to null (if the implementation permits it)
        hook.setDelay(null);
        assertNull("Delay should be null after setting null", delayField.get(hook));
    }
}
