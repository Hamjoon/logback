package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_STest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete subclass of the abstract class
        AbstractDiscriminator<String> discriminator = new AbstractDiscriminator<String>() {
            @Override
            public String getDiscriminatingValue(String event) {
                // For the purpose of this test the discriminating value is irrelevant
                return null;
            }

            @Override
            public String getKey() {
                return "testKey";
            }
        };

        // Initially the discriminator should not be started
        assertFalse("Discriminator should be not started before start()", discriminator.isStarted());

        // After calling start(), isStarted() must return true
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // After calling stop(), isStarted() must return false again
        discriminator.stop();
        assertFalse("Discriminator should be not started after stop()", discriminator.isStarted());
    }
}
