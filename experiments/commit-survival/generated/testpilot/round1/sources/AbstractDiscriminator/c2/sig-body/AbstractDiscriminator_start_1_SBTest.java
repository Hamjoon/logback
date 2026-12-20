package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a minimal concrete implementation of the abstract class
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

        // Before start() the discriminator must not be started
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // Invoke the method under test
        discriminator.start();

        // After start() the internal 'started' flag must be true
        assertTrue("Discriminator should be started after calling start()", discriminator.isStarted());
    }
}
