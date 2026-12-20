package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setEncoder_Test {

    private OutputStreamAppender<Object> appender;

    private ContextBase context;

    private ByteArrayOutputStream outputStream;

    @Mock
    private Encoder<Object> mockEncoder;

    /**
     * Minimal mock implementation of {@link Encoder}. It does nothing
     * but satisfies the interface contract so that it can be used in tests
     * that do not rely on actual encoding logic.
     */
    private static class MockEncoder<E> implements Encoder<E> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public byte[] encode(E event) {
            return new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        // The following methods are not part of the Encoder interface in the
        // version used for the test, so we omit the @Override annotation.
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op
        }

        public void addInfo(String msg) {
            // no‑op
        }

        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        public void addWarn(String msg) {
            // no‑op
        }

        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        public void addError(String msg) {
            // no‑op
        }

        public void addError(String msg, Throwable ex) {
            // no‑op
        }

//         @Override
//         public void setName(String name) {
//             // no‑op
//         }

//         @Override
//         public String getName() {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
        outputStream = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any resources it may hold
        appender.stop();
    }

    /**
     * Verify that {@code setEncoder} stores the supplied encoder and that
     * {@code getEncoder} returns exactly the same instance.
     */
    @Test
    void setEncoderShouldAssignEncoder() {
        // given – a mock encoder (provided by @Mock)
        // when
        appender.setEncoder(mockEncoder);
        // then
        assertSame(mockEncoder, appender.getEncoder(), "The encoder returned by getEncoder() should be the one set via setEncoder()");
    }

    /**
     * When the appender is started it must initialise the encoder with the
     * output stream that was supplied via {@code setOutputStream}.
     */
    @Test
    void startShouldInitializeEncoder() {
        // given
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(outputStream);
        // when
        appender.start();
        // then
        // The encoder's start method should be called exactly once.
        verify(mockEncoder, times(1)).start();
        // The appender is expected to be in the started state.
        assertTrue(appender.isStarted(), "Appender should be started after calling start()");
    }

    /**
     * Verify that a {@code null} encoder can be set without throwing and that
     * {@code getEncoder()} returns {@code null}.
     */
    @Test
    void setEncoderAcceptsNull() {
        // when
        appender.setEncoder(null);
        // then
        assertNull(appender.getEncoder(), "getEncoder() should return null after setting a null encoder");
    }

    /**
     * Verify that a previously assigned encoder can be replaced by a new one.
     */
    @Test
    void setEncoderReplacesPreviousEncoder() {
        // given
        Encoder<Object> firstEncoder = new MockEncoder<>();
        Encoder<Object> secondEncoder = new MockEncoder<>();
        // when
        appender.setEncoder(firstEncoder);
        appender.setEncoder(secondEncoder);
        // then
        assertSame(secondEncoder, appender.getEncoder(), "After re‑assigning, getEncoder() must return the most recently set encoder");
    }

    /**
     * Verify that setting the same encoder instance twice does not change the
     * internal reference (no side‑effects are expected).
     */
    @Test
    void setEncoderSameInstanceNoChange() {
        // given
        Encoder<Object> encoder = new MockEncoder<>();
        appender.setEncoder(encoder);
        // when
        // same instance again
        appender.setEncoder(encoder);
        // then
        assertSame(encoder, appender.getEncoder(), "Re‑setting the identical encoder should leave the reference unchanged");
    }

    /**
     * Verify that {@code setEncoder} accepts a concrete subclass of {@link Encoder},
     * specifically {@link LayoutWrappingEncoder}.
     */
    @Test
    void setEncoderAcceptsLayoutWrappingEncoder() {
        // given
        LayoutWrappingEncoder<Object> layoutEncoder = new LayoutWrappingEncoder<>();
        // No layout is required for this test because {@code setEncoder} simply stores the reference.
        // when
        appender.setEncoder(layoutEncoder);
        // then
        assertSame(layoutEncoder, appender.getEncoder(), "LayoutWrappingEncoder instance should be stored unchanged");
    }

    /**
     * Ensure that {@code setEncoder} does **not** invoke any lifecycle methods
     * (init, start, stop, close) on the supplied encoder.
     */
    @Test
    void setEncoderDoesNotTriggerEncoderLifecycle() {
        // given
        Encoder<Object> spyEncoder = spy(new MockEncoder<>());
        // when
        appender.setEncoder(spyEncoder);
        // then – verify that none of the lifecycle methods were called
        verify(spyEncoder, never()).start();
        verify(spyEncoder, never()).stop();
    }

    /**
     * Simple concurrency sanity check: invoke {@code setEncoder} from multiple
     * threads simultaneously and verify that the final stored encoder is one
     * of the provided instances and that no exception is thrown.
     */
    @Test
    void setEncoderConcurrentInvocationsDoNotCorruptState() throws Exception {
        // given
        final Encoder<Object> encoderA = new MockEncoder<>();
        final Encoder<Object> encoderB = new MockEncoder<>();
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        // each task picks one of the two encoders at random and calls setEncoder
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                Encoder<Object> chosen = ThreadLocalRandom.current().nextBoolean() ? encoderA : encoderB;
                appender.setEncoder(chosen);
                return null;
            });
        }
        // when
        List<Future<Void>> futures = executor.invokeAll(tasks);
        // ensure all tasks completed without exception
        for (Future<Void> f : futures) {
            // will re‑throw any exception from the task
            f.get();
        }
        executor.shutdownNow();
        // then
        Encoder<Object> finalEncoder = appender.getEncoder();
        assertTrue(finalEncoder == encoderA || finalEncoder == encoderB, "Final encoder should be either encoderA or encoderB");
    }
}