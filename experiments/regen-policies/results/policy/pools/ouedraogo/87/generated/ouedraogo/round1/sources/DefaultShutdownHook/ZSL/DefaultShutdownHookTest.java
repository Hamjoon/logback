package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DefaultShutdownHookTest {

    private DefaultShutdownHook hook;
    private DefaultShutdownHook spyHook;
    private Context mockContext;

    @Before
    public void setUp() {
        // create a fresh instance before each test
        hook = new DefaultShutdownHook();
        // create a Mockito spy so we can verify protected calls like addInfo(...)
        spyHook = spy(new DefaultShutdownHook());
        // mock a Context – the actual implementation is not needed for these tests
        mockContext = mock(Context.class);
        spyHook.setContext(mockContext);
    }

    @After
    public void tearDown() {
        hook = null;
        spyHook = null;
        mockContext = null;
    }

    /**
     * Verify that a newly created hook uses the DEFAULT_DELAY (0 ms).
     */
    @Test
    public void defaultDelayIsZero() {
        assertThat("Default delay should be the constant DEFAULT_DELAY",
                hook.getDelay(), is(sameInstance(DefaultShutdownHook.DEFAULT_DELAY)));
        assertEquals("Default delay in milliseconds must be 0",
                0L, hook.getDelay().getMilliseconds());
    }

    /**
     * Verify that setDelay correctly updates the internal delay.
     */
    @Test
    public void setDelayUpdatesValue() {
        Duration newDelay = Duration.buildBySeconds(5); // 5 seconds → 5000 ms
        hook.setDelay(newDelay);
        assertThat("Delay after setter must be the same instance we passed",
                hook.getDelay(), is(sameInstance(newDelay)));
        assertEquals("Milliseconds representation must match", 5000L, hook.getDelay().getMilliseconds());
    }

    /**
     * When the delay is zero, run() must *not* log a sleeping message.
     * It should simply invoke the superclass stop() (which we cannot inspect directly,
     * but we can ensure no info message is emitted).
     */
    @Test
    public void runWithoutDelayDoesNotSleepOrLogInfo() {
        // Ensure the delay is the default (0 ms)
        spyHook.setDelay(DefaultShutdownHook.DEFAULT_DELAY);
        // Execute
        spyHook.run();
        // Verify that addInfo(String) was never called
        verify(spyHook, never()).addInfo(anyString());
        // No exception should be thrown – test passes if we reach this point
    }

    /**
     * When a positive delay is configured, run() must:
     *   1. Log an info message containing the textual representation of the delay.
     *   2. Actually sleep for at least the requested amount of time (within a small tolerance).
     */
    @Test
    public void runWithPositiveDelayLogsAndSleeps() {
        // Use a small, deterministic delay to keep the test fast
        long sleepMillis = 30L;
        Duration delay = Duration.buildByMilliseconds(sleepMillis);
        spyHook.setDelay(delay);

        // Capture start time
        long start = System.currentTimeMillis();

        // Execute
        spyHook.run();

        // Capture elapsed time
        long elapsed = System.currentTimeMillis() - start;

        // Verify that an info message was logged and contains the delay description
        verify(spyHook, atLeastOnce()).addInfo(matches("Sleeping for .*"));

        // Verify that we actually slept for at least the requested amount.
        // Allow a small tolerance because thread scheduling is not exact.
        assertTrue("run() should have slept for at least the configured delay",
                elapsed >= sleepMillis);
    }

    /**
     * Ensure that setDelay can accept a Duration built by any of the factory methods.
     */
    @Test
    public void setDelayAcceptsVariousFactories() {
        Duration minutes = Duration.buildByMinutes(2);
        hook.setDelay(minutes);
        assertEquals(2 * 60 * 1000L, hook.getDelay().getMilliseconds());

        Duration hours = Duration.buildByHours(1);
        hook.setDelay(hours);
        assertEquals(60 * 60 * 1000L, hook.getDelay().getMilliseconds());

        Duration days = Duration.buildByDays(0.5); // half a day = 12 hours
        hook.setDelay(days);
        assertEquals(12 * 60 * 60 * 1000L, hook.getDelay().getMilliseconds());
    }

    /**
     * Verify that the toString() representation of the delay is used in the log message.
     * This test indirectly checks that the message concatenation inside run()
     * uses the Duration's toString().
     */
    @Test
    public void runUsesDurationToStringInLogMessage() {
        Duration custom = Duration.buildBySeconds(1.23); // toString() will be something like "1.23 seconds"
        spyHook.setDelay(custom);
        spyHook.run();

        // Capture the exact message that was passed to addInfo
        verify(spyHook, atLeastOnce()).addInfo(eq("Sleeping for " + custom));
    }
}
