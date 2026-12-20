package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.FileSize;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link SizeAndTimeBasedRollingPolicy#toString()} implementation.
 *
 * The original test failed because {@link SizeAndTimeBasedRollingPolicy}
 * does not initialise its internal state until {@link SizeAndTimeBasedRollingPolicy#start()}
 * is invoked.  Without starting the policy the default {@code Object.toString()}
 * implementation is used, which yields a string such as
 * {@code "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@817018735"}.
 *
 * By starting the policy after configuring the mandatory properties we obtain
 * the descriptive string that contains the file name pattern and the maximum
 * file size.
 */
public class SizeAndTimeBasedRollingPolicy_toString_3_STest {

    private SizeAndTimeBasedRollingPolicy<Object> policy;

    @Before
    public void setUp() {
        // Create the policy instance (generic type is irrelevant for toString)
        policy = new SizeAndTimeBasedRollingPolicy<>();

        // Mock a Context – the policy requires a context but we do not need any real behaviour.
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);
    }

    @After
    public void tearDown() {
        if (policy != null) {
            policy.stop();   // clean up any resources the policy may have allocated
        }
    }

    @Test
    public void testToString() {
        // Configure the essential properties that appear in the toString output.
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log";
        policy.setFileNamePattern(pattern);

        FileSize maxSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(maxSize);

        // The policy must be started for its toString() implementation to be effective.
        policy.start();

        // Invoke toString() and verify the result.
        String description = policy.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", description);
        assertThat("Description should contain the file name pattern",
                description, Matchers.containsString(pattern));
        assertThat("Description should contain the max file size",
                description, Matchers.containsString("5MB"));
    }
}
