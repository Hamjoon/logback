package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AbstractDiscriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract class
        AbstractDiscriminator<Object> discriminator = new AbstractDiscriminator<Object>() {
            @Override
            public String getDiscriminatingValue(Object event) {
                return "dummy";
            }

            @Override
            public boolean isPostProcessing() {
                return false;
            }
        };

        // Before start() the discriminator must report not started
        assertFalse("Discriminator should not be started before start()", discriminator.isStarted());

        // Invoke start() (inherited from ContextAwareBase) which should set the started flag
        discriminator.start();

        // After start() the discriminator must report started
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());
    }
}
