package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code stop()} method of {@link AbstractDiscriminator}.
 */
public class AbstractDiscriminator_stop_2_STest {

    @Test
    public void testStop() throws Exception {
        // Create a minimal concrete implementation of the abstract class.
        AbstractDiscriminator<Object> discriminator = new AbstractDiscriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "value";
            }

            @Override
            public String getKey() {
                return "key";
            }
        };

        // Start the discriminator so that the internal 'started' flag becomes true.
        discriminator.start();

        // Access the private 'started' field via reflection.
        Field startedField = AbstractDiscriminator.class.getDeclaredField("started");
        startedField.setAccessible(true);

        // Verify that the discriminator is indeed started.
        assertTrue("Discriminator should be started after start()", (Boolean) startedField.get(discriminator));

        // Invoke stop() – the method under test.
        discriminator.stop();

        // Verify that the internal 'started' flag has been cleared.
        assertFalse("Discriminator should not be started after stop()", (Boolean) startedField.get(discriminator));
    }
}
