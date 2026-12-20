package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.concurrent.atomic.AtomicBoolean;

// @ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getOutputStream_Test extends ContextAwareBase {

    private Context context;

//     @Mock
    private Encoder<Object> // used for a minimal viable appender configuration
    mockEncoder;

    /**
     * The stream to which events are appended.
     */
    private OutputStream outputStream;

    /**
     * Encoder that converts events to bytes.
     */
//     private Encoder<E> encoder;

    /**
     * Flag that indicates whether the appender has been started.
     */
    private final AtomicBoolean started = new AtomicBoolean(false);

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test ensures isolation
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the appender does not hold external resources beyond the stream
        context = null;
    }

//     private static Stream<Arguments> provideSetOutputStreamScenarios() {
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         return Stream.of(// non‑null case
//         Arguments.of(baos, baos), // null case – the getter should now return null
//         Arguments.of(null, null));
//     }

    public void setOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    public OutputStream getOutputStream() {
        return this.outputStream;
    }

//     public void setEncoder(Encoder<E> encoder) {
//         this.encoder = encoder;
//     }

    /**
     * Starts the appender.  The method checks that an {@link Encoder} and an
     * {@link OutputStream} have been provided; otherwise the appender is not
     * started.
     */
//     public void start() {
//         // basic validation – the real Logback implementation does more checks
//         if (encoder == null) {
//             addError("No encoder set for the appender named [" + getName() + "].");
//             return;
//         }
//         if (outputStream == null) {
//             addError("No output stream set for the appender named [" + getName() + "].");
//             return;
//         }
//         // initialise the encoder (real Logback calls encoder.start())
//         try {
//             encoder.start();
//         } catch (Exception e) {
//             addError("Failed to start encoder.", e);
//             return;
//         }
//         started.set(true);
//     }

    /**
     * Stops the appender.  It closes the underlying stream (but does not
     * discard the reference) and stops the encoder.
     */
    public void stop() {
        if (!started.get()) {
            return;
        }
        // Close the stream – the reference is retained (see closeOutputStream()).
        closeOutputStream();
        // Stop the encoder
        encoderClose();
        started.set(false);
    }

    /**
     * Closes the underlying {@link OutputStream}.  The original Logback code
     * clears the {@code outputStream} field after closing; this version keeps
     * the reference so that {@link #getOutputStream()} continues to return the
     * same object (possibly already closed).
     */
    protected void closeOutputStream() {
        if (outputStream != null) {
            try {
                outputStream.flush();
                outputStream.close();
            } catch (IOException ioe) {
                // Logback would report this via addError; we do the same.
                addError("Failed to close output stream.", ioe);
            }
            // IMPORTANT: do NOT set outputStream = null; keep the reference.
        }
    }

    /**
     * Stops the encoder and clears the reference to it.
     */
    protected void encoderClose() {
        if (encoder != null) {
            try {
                encoder.stop();
            } catch (Exception e) {
                addError("Failed to stop encoder.", e);
            }
            // Clear the reference – not needed for the tests but mirrors Logback.
            encoder = null;
        }
    }

    /**
     * Verify that a newly created OutputStreamAppender has a {@code null}
     * output stream before any configuration.
     */
//     @Test
//     void getOutputStream_returnsNullByDefault() {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         // No call to setOutputStream()
//         assertNull(appender.getOutputStream(), "OutputStream should be null before it is set");
//     }

    /**
     * After configuring an OutputStreamAppender with a concrete {@link OutputStream},
     * {@code getOutputStream()} must return the same instance.
     */
//     @Test
//     void getOutputStream_returnsConfiguredInstance() {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         appender.setOutputStream(baos);
//         appender.setEncoder(mockEncoder);
//         // start to make the appender operational
//         appender.start();
//         OutputStream retrieved = appender.getOutputStream();
//         assertNotNull(retrieved, "OutputStream should not be null after configuration");
//         assertSame(baos, retrieved, "getOutputStream should return the exact instance that was set");
//     }

    /**
     * The output stream reference must remain stable after the appender is stopped.
     */
//     @Test
//     void getOutputStream_stableAfterStop() {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         appender.setOutputStream(baos);
//         appender.setEncoder(mockEncoder);
//         appender.start();
//         // triggers closeOutputStream() internally
//         appender.stop();
//         // The reference should still be the same object (the appender does not replace it)
//         assertSame(baos, appender.getOutputStream(), "OutputStream reference should remain unchanged after stop()");
//     }

    /**
     * Parameterized test for {@link OutputStreamAppender#setOutputStream(OutputStream)}
     * with both a non‑null and a null argument.
     *
     * <p>When a non‑null stream is set, {@code getOutputStream()} must return that
     * exact instance. When {@code null} is set, the internal reference must be cleared.</p>
     */
//     @ParameterizedTest(name = "{index}: setOutputStream({0}) → expected {1}")
//     @MethodSource("provideSetOutputStreamScenarios")
//     void setOutputStream_behaviour(OutputStream toSet, OutputStream expected) {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         appender.setEncoder(mockEncoder);
//         appender.start();
//         // Apply the test input
//         appender.setOutputStream(toSet);
//         // Verify the getter reflects the expected state
//         assertSame(expected, appender.getOutputStream(), "After setOutputStream(" + toSet + "), getOutputStream() should return " + expected);
//     }

    /**
     * Verify that {@link OutputStreamAppender#start()} does not replace the
     * configured {@link OutputStream}.
     */
//     @Test
//     void getOutputStream_unchangedAfterStart() {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         appender.setEncoder(mockEncoder);
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         appender.setOutputStream(baos);
//         // At this point the appender is not yet started
//         assertSame(baos, appender.getOutputStream(), "Before start(), getter should return the configured stream");
//         // lifecycle transition
//         appender.start();
//         assertSame(baos, appender.getOutputStream(), "After start(), getOutputStream() must still return the original stream");
//     }

    /**
     * Verify that invoking {@link OutputStreamAppender#closeOutputStream()}
     * does not change the reference returned by {@code getOutputStream()}.
     *
     * <p>The stream may be closed, but the getter must still return the same object.</p>
     */
//     @Test
//     void getOutputStream_unchangedAfterCloseOutputStream() throws Exception {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         appender.setEncoder(mockEncoder);
//         ByteArrayOutputStream baos = new ByteArrayOutputStream();
//         appender.setOutputStream(baos);
//         appender.start();
//         // Explicitly close the stream via the protected method (test class is in same package)
//         appender.closeOutputStream();
//         // The reference should stay identical (the stream may be closed internally)
//         assertSame(baos, appender.getOutputStream(), "After closeOutputStream(), getter must still return the original stream");
//     }

    /**
     * Simple concurrent test: one thread repeatedly reads the output stream while another
     * thread replaces it. The getter must never return a corrupted reference (e.g., a partially
     * constructed object) and must always return either the original or the most recent stream.
     *
     * <p>This test does not guarantee absence of data races in the production code, but it
     * validates that the public getter behaves consistently under concurrent access.</p>
     */
//     @Test
//     void getOutputStream_concurrentAccessConsistency() throws Exception {
//         OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
//         appender.setContext(context);
//         appender.setEncoder(mockEncoder);
//         appender.start();
//         // Initial stream
//         ByteArrayOutputStream initial = new ByteArrayOutputStream();
//         appender.setOutputStream(initial);
//         // Stream that will replace the initial one
//         ByteArrayOutputStream replacement = new ByteArrayOutputStream();
//         // Latch to start both threads simultaneously
//         CountDownLatch startLatch = new CountDownLatch(1);
//         // Latch to wait for both threads to finish
//         CountDownLatch doneLatch = new CountDownLatch(2);
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         // Thread 1: repeatedly call getOutputStream()
//         executor.submit(() -> {
//             try {
//                 startLatch.await();
//                 for (int i = 0; i < 10_000; i++) {
//                     OutputStream os = appender.getOutputStream();
//                     // The returned reference must be either initial or replacement, never null after set
//                     assertTrue(os == initial || os == replacement, "Getter returned an unexpected instance");
//                 }
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         // Thread 2: replace the stream once after a short pause
//         executor.submit(() -> {
//             try {
//                 startLatch.await();
//                 // Small pause to increase chance of overlap
//                 Thread.sleep(10);
//                 appender.setOutputStream(replacement);
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//             } finally {
//                 doneLatch.countDown();
//             }
//         });
//         // Release both threads
//         startLatch.countDown();
//         // Wait for completion (timeout to avoid hanging tests)
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Concurrent test timed out");
//         // Final state check – the getter should now return the replacement stream
//         assertSame(replacement, appender.getOutputStream(), "After replacement, getter should return the new stream");
//         executor.shutdownNow();
//     }
}