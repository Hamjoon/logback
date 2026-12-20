package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract class
        AbstractDiscriminator<String> discriminator = new AbstractDiscriminator<String>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "dummy";
            }

            @Override
            public String getKey() {
                return "dummyKey";
            }
        };

        // Before start() the discriminator must report not started
        assertFalse("Discriminator should not be started before start()", discriminator.isStarted());

        // After start() it should report started
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // After stop() it should report not started again
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());
    }
}
