package ch.qos.logback.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getOutputStream_Test {

    private Context context;

    @Mock
    private Encoder<Object> mockEncoder; // used for a minimal viable appender configuration

    @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test ensures isolation
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the appender does not hold external resources beyond the stream
        context = null;
    }

    private static Stream<Arguments> provideSetOutputStreamScenarios() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        return Stream.of(
                Arguments.of(baos, baos), // non‑null case
                Arguments.of(null, null) // null case – the getter should now return null
        );
    }

    /**
     * Verify that a newly created OutputStreamAppender has a {@code null}
     * output stream before any configuration.
     */
    @Test
    void getOutputStream_returnsNullByDefault() {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // No call to setOutputStream()
        assertNull(appender.getOutputStream(),
                "OutputStream should be null before it is set");
    }

    /**
     * After configuring an OutputStreamAppender with a concrete {@link OutputStream},
     * {@code getOutputStream()} must return the same instance.
     */
    @Test
    void getOutputStream_returnsConfiguredInstance() {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.setEncoder(mockEncoder);
        appender.start(); // start to make the appender operational
        OutputStream retrieved = appender.getOutputStream();
        assertNotNull(retrieved, "OutputStream should not be null after configuration");
        assertSame(baos, retrieved,
                "getOutputStream should return the exact instance that was set");
    }

    /**
     * The output stream reference must remain stable after the appender is stopped.
     */
    @Test
    void getOutputStream_stableAfterStop() {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.setEncoder(mockEncoder);
        appender.start();
        appender.stop(); // triggers closeOutputStream() internally
        // The reference should still be the same object (the appender does not replace it)
        assertSame(baos, appender.getOutputStream(),
                "OutputStream reference should remain unchanged after stop()");
    }

    /**
     * Parameterized test for {@link OutputStreamAppender#setOutputStream(OutputStream)}
     * with both a non‑null and a null argument.
     *
     * <p>When a non‑null stream is set, {@code getOutputStream()} must return that
     * exact instance. When {@code null} is set, the internal reference must be cleared.</p>
     */
    @ParameterizedTest(name = "{index}: setOutputStream({0}) → expected {1}")
    @MethodSource("provideSetOutputStreamScenarios")
    void setOutputStream_behaviour(OutputStream toSet, OutputStream expected) {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.start();
        // Apply the test input
        appender.setOutputStream(toSet);
        // Verify the getter reflects the expected state
        assertSame(expected, appender.getOutputStream(),
                "After setOutputStream(" + toSet + "), getOutputStream() should return " + expected);
    }

    /**
     * Verify that {@link OutputStreamAppender#start()} does not replace the
     * configured {@link OutputStream}.
     */
    @Test
    void getOutputStream_unchangedAfterStart() {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // At this point the appender is not yet started
        assertSame(baos, appender.getOutputStream(),
                "Before start(), getter should return the configured stream");
        // lifecycle transition
        appender.start();
        assertSame(baos, appender.getOutputStream(),
                "After start(), getOutputStream() must still return the original stream");
    }

    /**
     * Verify that invoking {@link OutputStreamAppender#closeOutputStream()}
     * does not change the reference returned by {@code getOutputStream()}.
     *
     * <p>The stream may be closed, but the getter must still return the same object.</p>
     */
    @Test
    void getOutputStream_unchangedAfterCloseOutputStream() throws Exception {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();
        // Explicitly close the stream via the protected method (test class is in same package)
        appender.closeOutputStream();
        // The reference should stay identical (the stream may be closed internally)
        assertSame(baos, appender.getOutputStream(),
                "After closeOutputStream(), getter must still return the original stream");
    }

    /**
     * Simple concurrent test: one thread repeatedly reads the output stream while another
     * thread replaces it. The getter must never return a corrupted reference (e.g., a partially
     * constructed object) and must always return either the original or the most recent stream.
     *
     * <p>This test does not guarantee absence of data races in the production code, but it
     * validates that the public getter behaves consistently under concurrent access.</p>
     */
    @Test
    void getOutputStream_concurrentAccessConsistency() throws Exception {
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setEncoder(mockEncoder);
        appender.start();

        // Initial stream
        ByteArrayOutputStream initial = new ByteArrayOutputStream();
        appender.setOutputStream(initial);

        // Stream that will replace the initial one
        ByteArrayOutputStream replacement = new ByteArrayOutputStream();

        // Latch to start both threads simultaneously
        CountDownLatch startLatch = new CountDownLatch(1);
        // Latch to wait for both threads to finish
        CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Thread 1: repeatedly call getOutputStream()
        executor.submit(() -> {
            try {
                startLatch.await();
                for (int i = 0; i < 10_000; i++) {
                    OutputStream os = appender.getOutputStream();
                    // The returned reference must be either initial or replacement, never null after set
                    assertTrue(os == initial || os == replacement,
                            "Getter returned an unexpected instance");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });

        // Thread 2: replace the stream once after a short pause
        executor.submit(() -> {
            try {
                startLatch.await();
                // Small pause to increase chance of overlap
                Thread.sleep(10);
                appender.setOutputStream(replacement);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });

        // Release both threads
        startLatch.countDown();

        // Wait for completion (timeout to avoid hanging tests)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Concurrent test timed out");

        // Final state check – the getter should now return the replacement stream
        assertSame(replacement, appender.getOutputStream(),
                "After replacement, getter should return the new stream");

        executor.shutdownNow();
    }
}