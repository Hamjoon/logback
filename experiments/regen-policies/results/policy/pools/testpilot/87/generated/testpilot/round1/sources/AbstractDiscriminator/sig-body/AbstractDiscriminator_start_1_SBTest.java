package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract class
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

        // Verify that the discriminator is not started before invoking start()
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // Call the method under test
        discriminator.start();

        // Verify that the started flag has been set to true
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());
    }
}
