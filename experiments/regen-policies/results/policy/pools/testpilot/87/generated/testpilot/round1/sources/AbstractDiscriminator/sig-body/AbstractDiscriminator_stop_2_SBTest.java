package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a minimal concrete implementation of the abstract class
        AbstractDiscriminator<String> discriminator = new AbstractDiscriminator<String>() {
            @Override
            public String getDiscriminatingValue(String event) {
                return "value";
            }

            @Override
            public String getKey() {
                return "key";
            }
        };

        // Start the discriminator to set the internal 'started' flag to true
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Invoke stop() and verify that the 'started' flag is cleared
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());
    }
}
