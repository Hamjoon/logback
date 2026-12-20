package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.time.Instant;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanAsynchronously_1_STest {

    /**
     * Verify that {@link TimeBasedArchiveRemover#cleanAsynchronously(Instant)} schedules the
     * {@code clean(Instant)} operation on a background thread and returns a {@link Future}
     * that completes after the cleaning logic has been executed.
     *
     * The test uses a concrete subclass that overrides {@code clean(Instant)} to set a flag.
     * After obtaining the {@code Future} we wait for its completion and assert that the flag
     * was indeed set, proving that the asynchronous cleaning was performed.
     */
    @Test
    public void testCleanAsynchronously() throws Exception {
        // Flag that will be set by the overridden clean method
        final AtomicBoolean cleaned = new AtomicBoolean(false);
        final Instant testInstant = Instant.now();

        // Subclass that overrides the protected clean method
        class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
            @Override
            protected void clean(Instant now) {
                // Record that the method was invoked and verify the passed instant
                if (now.equals(testInstant)) {
                    cleaned.set(true);
                }
            }
        }

        // Prepare the remover instance
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
        // A minimal context is sufficient; the remover only needs a non‑null context for logging
        remover.setContext(new ContextBase());

        // Invoke the asynchronous cleaning
        Future<?> future = remover.cleanAsynchronously(testInstant);
        assertNotNull("cleanAsynchronously should return a non‑null Future", future);

        // Wait for the task to finish (timeout to avoid hanging tests)
        future.get(5, TimeUnit.SECONDS);

        // Verify that the cleaning logic was actually executed
        assertTrue("The overridden clean method should have been called", cleaned.get());
        assertTrue("Future should be marked as done after get()", future.isDone());
    }
}
