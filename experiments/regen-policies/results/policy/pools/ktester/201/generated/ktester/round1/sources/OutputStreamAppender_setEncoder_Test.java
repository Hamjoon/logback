package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setEncoder_Test {

    private OutputStreamAppender<Object> appender;

    /**
     * A minimal concrete implementation of {@link Encoder} used for the
     * parameterized basic‑functionality tests. It does not perform any real
     * encoding – only the methods required by the {@code Encoder} contract are
     * implemented with trivial behaviour.
     *
     * @param <E> the type of event the encoder handles
     */
    private static class DummyEncoder<E> implements Encoder<E> {

        private boolean started = false;

        // -----------------------------------------------------------------
        // Encoder (LifeCycle) methods
        // -----------------------------------------------------------------
        @Override
        public byte[] headerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return new byte[0];
        }

        @Override
        public byte[] encode(E event) {
            return new byte[0];
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // -----------------------------------------------------------------
        // ContextAware methods (no‑op implementations – sufficient for tests)
        // -----------------------------------------------------------------
        @Override
        public void setContext(Context context) {
            // No‑op for test purposes.
        }

        @Override
        public Context getContext() {
            // Not needed for these tests.
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // No‑op.
        }

        @Override
        public void addError(String msg) {
            // No‑op.
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // No‑op.
        }

        @Override
        public void addInfo(String msg) {
            // No‑op.
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // No‑op.
        }

        @Override
        public void addWarn(String msg) {
            // No‑op.
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // No‑op.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test case.
        appender = new OutputStreamAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any
        // resources it might have acquired (e.g., output streams).
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #setEncoder_basicFunctionality}.
     *
     * @return a stream of {@link Arguments} containing an Encoder (or null) and a description.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicEncoderProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(new DummyEncoder<>(), "Assign a concrete DummyEncoder and verify retrieval"), org.junit.jupiter.params.provider.Arguments.of(null, "Assign null and verify that getEncoder() returns null"));
    }

    @Test
    void setEncoder_assignsEncoderSuccessfully(@Mock Encoder<Object> mockEncoder) {
        // GIVEN – a mock Encoder instance (provided by Mockito)
        // WHEN – the encoder is set on the appender
        appender.setEncoder(mockEncoder);
        // THEN – the same instance must be returned by getEncoder()
        assertSame(mockEncoder, appender.getEncoder(), "The encoder returned by getEncoder() should be the same instance that was set.");
    }

    @Test
    void setEncoder_allowsNullEncoder() {
        // GIVEN – no encoder (null)
        // WHEN – we explicitly set a null encoder
        appender.setEncoder(null);
        // THEN – getEncoder() should return null
        assertNull(appender.getEncoder(), "When a null encoder is set, getEncoder() must return null.");
    }

    @Test
    void setEncoder_beforeStart_doesNotTriggerEncoderStart(@Mock Encoder<Object> mockEncoder) {
        // GIVEN – an encoder that has not been started yet
        // (the mock has no behavior; we only verify interactions)
        // WHEN – we set the encoder but do NOT start the appender
        appender.setEncoder(mockEncoder);
        // THEN – the encoder's start method must not have been called yet
        // (Encoder extends LifeCycle, which defines start(); we verify no interaction)
        verifyNoInteractions(mockEncoder);
    }

    @Test
    void setEncoder_thenStart_initialisesEncoder(@Mock Encoder<Object> mockEncoder) {
        // GIVEN – an encoder mock and an appender with the encoder set
        appender.setEncoder(mockEncoder);
        // WHEN – the appender is started
        appender.start();
        // THEN – the encoder's start method should be invoked exactly once.
        verify(mockEncoder, times(1)).start();
    }

    /**
     * Parameterized test covering the two basic scenarios described in the
     * JSON test case file:
     * <ul>
     *   <li>assigning a non‑null {@link DummyEncoder}</li>
     *   <li>assigning {@code null}</li>
     * </ul>
     *
     * The test asserts that {@link OutputStreamAppender#getEncoder()} returns
     * exactly the instance that was passed to {@code setEncoder}.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("basicEncoderProvider")
    void setEncoder_basicFunctionality(Encoder<Object> encoder, String description) {
        // WHEN – set the encoder (could be null)
        appender.setEncoder(encoder);
        // THEN – getEncoder must return the same reference (or null)
        assertSame(encoder, appender.getEncoder(), "getEncoder() should return the exact instance supplied to setEncoder().");
    }
}
