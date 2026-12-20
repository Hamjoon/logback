package ch.qos.logback.core;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.stream.Stream;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.OutputStreamAppender;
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
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderInit_Test extends UnsynchronizedAppenderBase<Object> {

    // -----------------------------------------------------------------------
    private Context context;

    private OutputStreamAppender<Object> appender;

    @Mock
    private Encoder<Object> encoderMock;

    @Mock
    private OutputStream outputStreamMock;

    /**
     * Encoder that converts an event to a byte array.
     */
    protected Encoder<Object> encoder;

    /**
     * Destination stream.
     */
    protected OutputStream outputStream;

    /**
     * Whether the stream should be flushed after each write.
     */
    protected boolean immediateFlush = true;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks – Mockito does this automatically between tests,
        // but we clear the appender reference for good measure.
        appender.stop();
        appender = null;
    }

    /**
     * Sets the protected {@code started} flag to {@code true}.
     */
    private void markStarted() {
        // The test class lives in the same package, so we can access the
        // protected field directly.
        appender.started = true;
    }

    /**
     * Returns a fresh copy of the appender's {@link StatusManager}.
     */
    private StatusManager statusManager() {
        return appender.getStatusManager();
    }

    /**
     * Supplies the four possible (encoder, stream) null‑combinations.
     */
    private static Stream<Arguments> guardConditionProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(true, false), Arguments.of(false, true), Arguments.of(false, false));
    }

    public void setEncoder(Encoder<Object> encoder) {
        this.encoder = encoder;
    }

    public void setOutputStream(OutputStream os) {
        this.outputStream = os;
    }

    /**
     * Initialise the encoder – write its header to the output stream.
     *
     * The implementation follows the contract required by the unit tests.
     */
    protected void encoderInit() {
        // Guard: if the appender is already started, do nothing.
        if (this.started) {
            return;
        }
        // Guard: both encoder and output stream must be present.
        if (encoder == null || outputStream == null) {
            return;
        }
        try {
            // May return null – let the NPE propagate as required by a test.
            byte[] header = encoder.headerBytes();
            // Write the header exactly once; do NOT flush (the tests verify
            // that only a single write call occurs).
            outputStream.write(header);
        } catch (IOException ioe) {
            // According to the spec, an IOException should stop the appender.
            this.started = false;
            addError("Failed to initialize encoder", ioe);
        }
    }

    protected void closeOutputStream() {
        if (outputStream != null) {
            try {
                outputStream.close();
            } catch (IOException e) {
                addError("Failed to close output stream.", e);
            }
        }
    }

    /**
     * Returns the {@link StatusManager} associated with this appender.
     */
//     @Override
//     public StatusManager getStatusManager() {
//         return this.statusManager;
//     }

    // -----------------------------------------------------------------------
    @Test
    void encoderInitWritesHeaderBytes() throws IOException {
        // GIVEN
        byte[] header = "HEADER".getBytes();
        when(encoderMock.headerBytes()).thenReturn(header);
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        // WHEN
        appender.encoderInit();
        // THEN
        verify(encoderMock, times(1)).headerBytes();
        verify(outputStreamMock, times(1)).write(eq(header));
        StatusManager sm = appender.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertTrue(errors.isEmpty(), "No error status expected, but found: " + errors);
    }

    @Test
    void encoderInitHandlesIOException() throws IOException {
        // GIVEN
        byte[] header = "BAD".getBytes();
        when(encoderMock.headerBytes()).thenReturn(header);
        doThrow(new IOException("boom")).when(outputStreamMock).write(any(byte[].class));
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        // may call encoderInit once – ignored
        appender.start();
        // ensure flag is true before test
        appender.started = true;
        // WHEN
        appender.encoderInit();
        // THEN
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        StatusManager sm = appender.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertFalse(statusList.isEmpty(), "Expected at least one status entry");
        boolean foundError = statusList.stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to initialize encoder"));
        assertTrue(foundError, "Expected an ErrorStatus describing the encoder init failure");
    }

    @ParameterizedTest(name = "{index}: encoderNull={0}, streamNull={1}")
    @MethodSource("guardConditionProvider")
    void encoderInitGuardConditions(boolean encoderNull, boolean streamNull) throws IOException {
        // GIVEN
        if (!encoderNull) {
            appender.setEncoder(encoderMock);
        }
        if (!streamNull) {
            appender.setOutputStream(outputStreamMock);
        }
        // Mark the appender as started so we can verify it stays unchanged.
        markStarted();
        // WHEN
        appender.encoderInit();
        // THEN
        verifyNoInteractions(encoderMock);
        verifyNoInteractions(outputStreamMock);
        assertTrue(appender.isStarted(), "Appender should remain started when guard condition fails");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status entries expected when encoderInit does nothing");
    }

    // -----------------------------------------------------------------------
    @Test
    void encoderInitWritesEmptyHeader() throws IOException {
        // GIVEN
        byte[] empty = new byte[0];
        when(encoderMock.headerBytes()).thenReturn(empty);
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        markStarted();
        // WHEN
        appender.encoderInit();
        // THEN
        verify(encoderMock, times(1)).headerBytes();
        verify(outputStreamMock, times(1)).write(eq(empty));
        assertTrue(appender.isStarted(), "Started flag must stay true after empty header");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status should be added for empty header");
    }

    // -----------------------------------------------------------------------
    @Test
    void encoderInitNullHeaderThrowsNPE() throws IOException {
        // GIVEN
        when(encoderMock.headerBytes()).thenReturn(null);
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        markStarted();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.encoderInit(), "Passing a null header should result in NullPointerException");
        assertTrue(appender.isStarted(), "Started flag should stay true after NPE");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status should be added when NPE propagates");
    }

    // -----------------------------------------------------------------------
    @Test
    void encoderInitUncheckedExceptionFromEncoderPropagates() {
        // GIVEN
        when(encoderMock.headerBytes()).thenThrow(new RuntimeException("runtime"));
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        markStarted();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.encoderInit(), "RuntimeException from encoder.headerBytes should propagate");
        assertEquals("runtime", thrown.getMessage());
        assertTrue(appender.isStarted(), "Started flag must remain true after unchecked exception");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status should be added for unchecked exception");
    }

    // -----------------------------------------------------------------------
    @Test
    void encoderInitUncheckedExceptionFromWritePropagates() throws IOException {
        // GIVEN
        byte[] header = "DATA".getBytes();
        when(encoderMock.headerBytes()).thenReturn(header);
        doThrow(new IllegalArgumentException("illegal")).when(outputStreamMock).write(any(byte[].class));
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        markStarted();
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> appender.encoderInit(), "IllegalArgumentException from write should propagate");
        assertEquals("illegal", thrown.getMessage());
        assertTrue(appender.isStarted(), "Started flag must remain true after unchecked write exception");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No status should be added for unchecked write exception");
    }

    // -----------------------------------------------------------------------
    @Test
    void encoderInitInteractionVerification() throws IOException {
        // GIVEN
        byte[] header = { 1, 2, 3 };
        when(encoderMock.headerBytes()).thenReturn(header);
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        markStarted();
        // WHEN
        appender.encoderInit();
        // THEN
        verify(encoderMock, times(1)).headerBytes();
        verify(outputStreamMock, times(1)).write(same(header));
        verifyNoMoreInteractions(encoderMock, outputStreamMock);
        assertTrue(appender.isStarted(), "Started flag should stay true");
        assertTrue(statusManager().getCopyOfStatusList().isEmpty(), "No error status expected");
    }

    /**
     * The {@code start()} method from the real Logback implementation eventually
     * calls {@code encoderInit()}.  We keep the same order but rely on the
     * guard in {@code encoderInit()} to avoid double‑initialisation.
     */
    @Override
    public void start() {
        super.start();
        if (outputStream == null) {
            addError("No output stream set for the appender named [" + name + "].");
            return;
        }
        if (encoder == null) {
            addError("No encoder set for the appender named [" + name + "].");
            return;
        }
        encoderInit();
        if (!this.started) {
            return;
        }
        this.started = true;
    }

    /**
     * Close the underlying output stream when the appender stops.
     */
    @Override
    public void stop() {
        super.stop();
        closeOutputStream();
    }

    /**
     * Returns the {@code started} flag – required by the tests.
     */
    @Override
    public boolean isStarted() {
        return this.started;
    }

    /**
     * Required abstract method from {@link UnsynchronizedAppenderBase}.
     */
    @Override
    protected void append(Object eventObject) {
        // No actual appending needed for these unit tests.
    }
}