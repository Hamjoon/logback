package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.io.IOException;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setEncoder_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private ContextBase context;

    /**
     * Minimal {@link Encoder} implementation that simply writes the
     * {@code toString()} representation of the event to the output stream.
     */
    private static class SimpleStringEncoder<E> extends ContextAwareBase implements Encoder<E> {

        @Override
        public byte[] encode(E event) {
            return event == null ? new byte[0] : event.toString().getBytes();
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
        public void start() {
            // No lifecycle actions needed.
        }

        @Override
        public void stop() {
            // No lifecycle actions needed.
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /**
     * Minimal {@link Layout} implementation that returns the {@code toString()}
     * representation of the event.
     */
    private static class SimpleLayout<E> extends ContextAwareBase implements Layout<E> {

        @Override
        public String doLayout(E event) {
            return event == null ? "" : event.toString();
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            // Simple content type; not used by the tests.
            return "text/plain";
        }

        @Override
        public void start() {
            // nothing to do
        }

        @Override
        public void stop() {
            // nothing to do
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance.
        context = new ContextBase();
    }

    /**
     * Supplies parameters for the simple “store‑and‑retrieve” tests.
     */
    private static Stream<Encoder<?>> simpleEncoderProvider() {
        return Stream.of(new SimpleStringEncoder<>(), null);
    }

    /**
     * Verify that {@code setEncoder} stores the supplied encoder and that {@code getEncoder}
     * returns the same instance.
     */
    @Test
    void setEncoderStoresEncoder() {
        // GIVEN
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = mock(Encoder.class);
        // WHEN
        appender.setEncoder(mockEncoder);
        // THEN
        assertSame(mockEncoder, appender.getEncoder(), "The encoder returned by getEncoder() should be the same instance passed to setEncoder()");
    }

    /**
     * Verify that setting a {@code null} encoder does not cause an exception and that
     * {@code getEncoder} subsequently returns {@code null}.
     */
    @Test
    void setEncoderAcceptsNull() {
        // GIVEN
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // WHEN
        appender.setEncoder(null);
        // THEN
        assertNull(appender.getEncoder(), "After setting a null encoder, getEncoder() should return null");
    }

    /**
     * Integration‑style test: use a real {@link LayoutWrappingEncoder} with a simple
     * {@link SamplePatternLayout}. After calling {@code setEncoder} and {@code start()},
     * the appender should be able to start and stop without throwing, which demonstrates
     * that the encoder has been correctly wired.
     */
    @Test
    void setEncoderWithRealEncoderAllowsStartAndStop() {
        // GIVEN
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // a dummy output stream so that the appender can write to something
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // a minimal layout that produces a constant string for any event
        SimpleLayout<Object> layout = new SimpleLayout<>();
        layout.setContext(context);
        layout.start();
        // real encoder that wraps the layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(context);
        encoder.setLayout(layout);
        encoder.start();
        // WHEN
        appender.setEncoder(encoder);
        // should initialise the encoder internally
        appender.start();
        // should close the encoder internally
        appender.stop();
        // THEN
        // No exception means the encoder was accepted and the lifecycle methods were
        // executed without error. We also assert that the encoder reference is still the same.
        assertSame(encoder, appender.getEncoder(), "The encoder stored in the appender should be the one we set before start()");
    }

    @Test
    void successiveSetEncoderReplacesPrevious() {
        // GIVEN
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        Encoder<Object> first = new SimpleStringEncoder<>();
        Encoder<Object> second = new SimpleStringEncoder<>();
        // WHEN
        appender.setEncoder(first);
        appender.setEncoder(second);
        // THEN
        assertSame(second, appender.getEncoder(), "After two different setEncoder calls, getEncoder() must return the second instance");
    }

    @Test
    void repeatedSetEncoderWithSameInstanceDoesNotThrow() {
        // GIVEN
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        Encoder<Object> encoder = new SimpleStringEncoder<>();
        // WHEN / THEN – no exception expected
        assertDoesNotThrow(() -> {
            appender.setEncoder(encoder);
            appender.setEncoder(encoder);
        }, "Calling setEncoder with the same instance twice should not throw");
        assertSame(encoder, appender.getEncoder(), "The stored encoder should still be the original instance");
    }

    @Test
    void concurrentSetEncoderDoesNotCorruptState() throws InterruptedException, ExecutionException {
        // GIVEN
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        Encoder<Object> encoderA = new SimpleStringEncoder<>();
        Encoder<Object> encoderB = new SimpleStringEncoder<>();
        Callable<Void> taskA = () -> {
            appender.setEncoder(encoderA);
            return null;
        };
        Callable<Void> taskB = () -> {
            appender.setEncoder(encoderB);
            return null;
        };
        // WHEN – run both assignments concurrently
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Void> fA = exec.submit(taskA);
        Future<Void> fB = exec.submit(taskB);
        // propagate possible exceptions
        fA.get();
        fB.get();
        exec.shutdownNow();
        // THEN – no exception and final value is one of the two we set
        Encoder<Object> finalEncoder = appender.getEncoder();
        assertTrue(finalEncoder == encoderA || finalEncoder == encoderB, "After concurrent assignments the stored encoder must be either encoderA or encoderB");
    }

    @Test
    void setEncoderDoesNotInvokeFaultyEncoder(@Mock Encoder<Object> faultyEncoder) throws Exception {
        // GIVEN – make the mock throw when encode() is called
        // Use lenient stubbing because the method is never invoked in this test.
        lenient().when(faultyEncoder.encode(any())).thenThrow(new RuntimeException("encode failure"));
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        // WHEN – only setEncoder is called (no append)
        assertDoesNotThrow(() -> appender.setEncoder(faultyEncoder), "setEncoder should store the reference without invoking encode()");
        // THEN – the stored reference is exactly the mock we passed
        assertSame(faultyEncoder, appender.getEncoder(), "The getter must return the faulty encoder instance");
    }

    @Test
    void setEncoderAfterStartUpdatesEncoderUsedForSubsequentAppends() throws Exception {
        // GIVEN – appender with a real output stream
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        // initial encoder (simple, deterministic)
        SimpleStringEncoder<Object> initialEncoder = new SimpleStringEncoder<>();
        appender.setEncoder(initialEncoder);
        // lifecycle start – binds the initial encoder
        appender.start();
        // NEW encoder – we spy on it to verify encode() is called
        Encoder<Object> spyEncoder = spy(new SimpleStringEncoder<>());
        // replace encoder after start
        appender.setEncoder(spyEncoder);
        // WHEN – log a single event
        String event = "hello-world";
        // UnsynchronizedAppenderBase provides this public method
        appender.doAppend(event);
        // THEN – the spy's encode method must have been invoked once with the event
        verify(spyEncoder, times(1)).encode(event);
        // also ensure the old encoder was not used for this event
        // (cannot verify directly, but the output content should match spy's encode)
        String written = baos.toString();
        assertEquals(event, written, "The bytes written to the output stream must correspond to the event encoded by the new encoder");
    }
}
