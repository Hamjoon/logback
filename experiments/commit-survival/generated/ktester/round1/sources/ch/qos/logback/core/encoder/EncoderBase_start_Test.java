package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;

class EncoderBase_start_Test {

    /**
     * Concrete instance used in the tests.
     */
    private EncoderBase<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal concrete implementation of EncoderBase for the generic tests.
        encoder = new EncoderBase<String>() {

            public byte[] encode(String event) {
                // No‑op – the test does not care about the encoded bytes.
                return new byte[0];
            }

            public void close() {
                // No‑op – not needed for start/stop tests.
            }

            public byte[] headerBytes() {
                // No header needed for the test.
                return new byte[0];
            }

            public byte[] footerBytes() {
                // No footer needed for the test.
                return new byte[0];
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        encoder = null;
    }

    @Test
    void startShouldMarkEncoderAsStarted() {
        // given – the encoder has just been created and therefore is not started
        assertFalse(encoder.isStarted(), "Encoder should be stopped before start() is called");
        // when
        encoder.start();
        // then – the started flag must be true
        assertTrue(encoder.isStarted(), "Encoder should be marked as started after start()");
    }

    @Test
    void startIsIdempotent() {
        // first invocation
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must be started after first call");
        // second invocation – should leave the flag true and not throw
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must remain started after a second start() call (idempotent)");
    }

    @Test
    void newlyCreatedEncoderReportsNotStarted() {
        // without invoking start(), the encoder must report false
        assertFalse(encoder.isStarted(), "Fresh EncoderBase instance should report not started");
    }

    @Test
    void startConcurrentlyFromMultipleThreads() throws InterruptedException {
        // Arrange: a pool with several threads all calling start()
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal ready
                readyLatch.countDown();
                try {
                    // wait for the go‑signal
                    startLatch.await();
                } catch (InterruptedException ignored) {
                }
                // the method under test
                encoder.start();
                // signal completion
                doneLatch.countDown();
            });
        }
        // Wait until all threads are ready, then release them simultaneously
        readyLatch.await();
        startLatch.countDown();
        // wait for all threads to finish
        doneLatch.await();
        executor.shutdownNow();
        // Assert: after all concurrent invocations the encoder is started
        assertTrue(encoder.isStarted(), "Encoder must be started after concurrent start() calls");
    }

    @Test
    void startAfterStopShouldResetStartedFlag() {
        // start first, then stop (stop() is defined in EncoderBase's super‑class)
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must be started before stop()");
        // expected to set started = false
        encoder.stop();
        assertFalse(encoder.isStarted(), "Encoder should report not started after stop()");
        // start again
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder must be started again after calling start() post‑stop");
    }

    @Test
    void subclassOverridesStartAndCallsSuper() {
        // Create a subclass that overrides start() but still invokes super.start()
        EncoderBase<String> subclassEncoder = new EncoderBase<String>() {

            public byte[] encode(String event) {
                return new byte[0];
            }

            public void close() {
                // No‑op
            }

            public byte[] headerBytes() {
                return new byte[0];
            }

            public byte[] footerBytes() {
                return new byte[0];
            }

            public void start() {
                // Additional behaviour could be added here.
                // For the test we simply delegate to the super implementation.
                super.start();
            }
        };
        // Verify default state
        assertFalse(subclassEncoder.isStarted(), "Subclass encoder should initially be not started");
        // Invoke the overridden start()
        subclassEncoder.start();
        // The super.start() must have set the flag to true
        assertTrue(subclassEncoder.isStarted(), "After subclass start() that calls super.start(), encoder must be started");
    }
}
