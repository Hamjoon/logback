package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code stop()} method of {@link AbstractDiscriminator}.
 */
public class AbstractDiscriminator_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create a minimal concrete implementation of the abstract class.
        AbstractDiscriminator<String> discriminator = new AbstractDiscriminator<String>() {
            @Override
            public String getDiscriminatingValue(String event) {
                return null;
            }

            @Override
            public String getKey() {
                return "testKey";
            }
        };

        // Start the discriminator so that the internal 'started' flag becomes true.
        discriminator.start();

        // Access the private 'started' field via reflection.
        Field startedField = AbstractDiscriminator.class.getDeclaredField("started");
        startedField.setAccessible(true);

        // Verify that the discriminator is marked as started.
        assertTrue("Discriminator should be started after start()", (Boolean) startedField.get(discriminator));

        // Invoke stop() and verify that the flag is cleared.
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", (Boolean) startedField.get(discriminator));
    }
}
