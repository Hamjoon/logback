package ch.qos.logback.core.sift;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AbstractDiscriminator_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract class
        AbstractDiscriminator<String> discriminator = new AbstractDiscriminator<String>() {
            @Override
            public String getKey() {
                // a dummy key – not used in this test
                return "dummyKey";
            }

            @Override
            public String getDiscriminatingValue(String event) {
                // Simple stub implementation
                return "stub";
            }

            // Expose the protected 'started' flag for verification
            public boolean isStarted() {
                return this.started;
            }
        };

        // Initially the discriminator should not be started
        assertThat(discriminator.isStarted(), Matchers.is(false));

        // Start the discriminator and verify the flag changes
        discriminator.start();
        assertThat(discriminator.isStarted(), Matchers.is(true));

        // Invoke stop() and verify the flag is cleared
        discriminator.stop();
        assertThat(discriminator.isStarted(), Matchers.is(false));
    }
}
