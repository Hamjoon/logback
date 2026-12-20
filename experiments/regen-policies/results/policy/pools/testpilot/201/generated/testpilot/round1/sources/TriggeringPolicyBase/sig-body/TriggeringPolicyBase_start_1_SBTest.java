package ch.qos.logback.core.rolling;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

/**
 * Tests the {@link TriggeringPolicyBase#start()} method.
 */
public class TriggeringPolicyBase_start_1_SBTest {

    @Test
    public void testStart() {
        // Create a concrete instance of the abstract TriggeringPolicyBase
        TriggeringPolicyBase<Object> policy = new TriggeringPolicyBase<Object>() {
            @Override
            public boolean isTriggeringEvent(File file, Object event) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // Before start() the policy must not be started
        assertThat("Policy should not be started before start() is called",
                policy.isStarted(), Matchers.is(false));

        // Invoke the method under test
        policy.start();

        // After start() the policy must report that it is started
        assertThat("Policy should be started after start() is called",
                policy.isStarted(), Matchers.is(true));
    }
}
