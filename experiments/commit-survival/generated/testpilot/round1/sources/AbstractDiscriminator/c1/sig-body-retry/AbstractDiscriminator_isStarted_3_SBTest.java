package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractDiscriminator_isStarted_3_SBTest {

    @Test
    public void testIsStarted() {
        // Create a minimal concrete implementation of the abstract class
        AbstractDiscriminator<Object> discriminator = new AbstractDiscriminator<Object>() {
            @Override
            public String getKey() {
                // a dummy key – the actual value is irrelevant for this test
                return "dummyKey";
            }

            @Override
            public String getDiscriminatingValue(Object event) {
                // a dummy discriminating value – the actual value is irrelevant for this test
                return "dummyValue";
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
