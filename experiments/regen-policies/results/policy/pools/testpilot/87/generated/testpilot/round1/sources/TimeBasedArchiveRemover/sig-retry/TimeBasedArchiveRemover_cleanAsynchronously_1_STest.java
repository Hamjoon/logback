package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.time.Instant;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_cleanAsynchronously_1_STest {

    /**
     * Verify that {@code cleanAsynchronously(Instant)} returns a {@link Future},
     * that the future completes, and that the underlying {@code clean(Instant)} logic
     * is actually executed.  The test uses a concrete subclass that overrides the
     * public {@code clean(Instant)} method to set a flag when it is invoked.
     */
    @Test
    public void testCleanAsynchronously() throws Exception {
        // Arrange – a concrete remover that records whether clean() was called
        class TestRemover extends TimeBasedArchiveRemover {
            volatile boolean cleaned = false;

            TestRemover() {
                // TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
                // Provide minimal, non‑null instances.
                super(new FileNamePattern("dummy", new ContextBase()), new RollingCalendar());
                // The superclass expects a context; provide a minimal one.
                setContext(new ContextBase());
            }

            @Override
            public void clean(Instant now) {
                cleaned = true; // record invocation
            }
        }

        TestRemover remover = new TestRemover();

        // Act – invoke the asynchronous cleaning
        Instant now = Instant.now();
        Future<?> future = remover.cleanAsynchronously(now);

        // Assert – the future must be non‑null
        assertNotNull("cleanAsynchronously should return a non‑null Future", future);

        // Wait for the asynchronous task to finish (timeout to avoid hanging tests)
        future.get(5, TimeUnit.SECONDS);

        // The task should be completed
        assertTrue("Future should be done after get()", future.isDone());

        // The overridden clean method must have been called
        assertTrue("clean(Instant) should have been executed", remover.cleaned);
    }
}
