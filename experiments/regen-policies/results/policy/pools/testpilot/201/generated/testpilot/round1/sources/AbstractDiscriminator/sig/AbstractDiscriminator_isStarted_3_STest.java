package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract class
        AbstractDiscriminator<Object> discriminator = new AbstractDiscriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "dummy";
            }
        };

        // Before any lifecycle call the discriminator must not be started
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // Provide the required key and start the discriminator
        discriminator.setKey("testKey");
        discriminator.start();

        // After start() the discriminator must report as started
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // Stopping the discriminator must reset the started flag
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());
    }
}
