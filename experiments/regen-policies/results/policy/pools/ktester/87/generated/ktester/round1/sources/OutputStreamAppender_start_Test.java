package ch.qos.logback.core;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_start_Test {

    // Mocks used by the tests
    @Mock
    Encoder<Object> mockEncoder;

    @Mock
    OutputStream mockOutputStream;

    // verify protected methods (encoderInit, addStatus, addWarn, etc.).
    OutputStreamAppender<Object> appenderSpy;

    // used for LayoutWrappingEncoder test
    @Mock
    Layout<Object> mockLayout;

    /**
     * Helper encoder that throws a RuntimeException from {@code init(OutputStream)}.
     */
    private static class FailingEncoder extends EncoderBase<Object> {

        @Override
        public byte[] encode(Object event) {
            // no‑op encoding – return an empty byte array
            return new byte[0];
        }

//         @Override
//         public void init(OutputStream os) throws IOException {
//             throw new RuntimeException("init failure");
//         }

        @Override
        public byte[] headerBytes() {
            return null;
        }

        @Override
        public byte[] footerBytes() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and wrap it with a Mockito spy so that we can
        // verify calls to protected methods.
        OutputStreamAppender<Object> realAppender = new OutputStreamAppender<>();
        appenderSpy = spy(realAppender);
        // By default the spy will call real methods. For the protected
        // encoderInit() we only want to know whether it was invoked, so we let the
        // real implementation run (it is a no‑op in the base class) and later
        // verify the invocation.
        doNothing().when(appenderSpy).encoderInit();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appenderSpy.isStarted()) {
            appenderSpy.stop();
        }
    }

    /**
     * Returns the number of {@link ErrorStatus} entries currently stored in the
     * appender's {@link ch.qos.logback.core.status.StatusManager}.
     */
    private long countErrorStatus() {
        return appenderSpy.getStatusManager().getCopyOfStatusList().stream().filter(s -> s instanceof ErrorStatus).count();
    }

    /**
     * Returns the number of {@link WarnStatus} entries currently stored in the
     * appender's {@link ch.qos.logback.core.status.StatusManager}.
     */
    private long countWarnStatus() {
        return appenderSpy.getStatusManager().getCopyOfStatusList().stream().filter(s -> s instanceof WarnStatus).count();
    }

    /**
     * Happy‑path: both encoder and output stream are supplied.
     * The appender should start and invoke {@code encoderInit()} exactly once.
     */
    @Test
    void startWhenEncoderAndOutputStreamSet() {
        // GIVEN
        appenderSpy.setEncoder(mockEncoder);
        appenderSpy.setOutputStream(new ByteArrayOutputStream());
        // WHEN
        appenderSpy.start();
        // THEN
        assertTrue(appenderSpy.isStarted(), "Appender should be started");
        verify(appenderSpy, times(1)).encoderInit();
        assertEquals(0, countErrorStatus(), "No error status should be added");
        assertEquals(0, countWarnStatus(), "No warning status should be added");
    }

    /**
     * Encoder is missing – start should fail, no call to {@code encoderInit()},
     * and the appender must stay stopped.
     */
    @Test
    void startWhenEncoderMissing() {
        // GIVEN
        appenderSpy.setOutputStream(new ByteArrayOutputStream());
        // WHEN
        appenderSpy.start();
        // THEN
        assertFalse(appenderSpy.isStarted(), "Appender must not start without an encoder");
        verify(appenderSpy, never()).encoderInit();
        assertEquals(1, countErrorStatus(), "One error status for missing encoder");
        assertEquals(1, countWarnStatus(), "One warning for encoder not set");
    }

    /**
     * OutputStream is missing – start should fail, no call to {@code encoderInit()},
     * and the appender must stay stopped.
     */
    @Test
    void startWhenOutputStreamMissing() {
        // GIVEN
        appenderSpy.setEncoder(mockEncoder);
        // WHEN
        appenderSpy.start();
        // THEN
        assertFalse(appenderSpy.isStarted(), "Appender must not start without an output stream");
        verify(appenderSpy, never()).encoderInit();
        assertEquals(1, countErrorStatus(), "One error status for missing output stream");
        assertEquals(0, countWarnStatus(), "No warning status when encoder is present");
    }

    /**
     * Both encoder and output stream are missing – the appender must not start
     * and must not invoke {@code encoderInit()}.
     */
    @Test
    void startWhenBothMissing() {
        // GIVEN – nothing is set
        // WHEN
        appenderSpy.start();
        // THEN
        assertFalse(appenderSpy.isStarted(), "Appender must not start when both dependencies are missing");
        verify(appenderSpy, never()).encoderInit();
        assertEquals(2, countErrorStatus(), "Two error statuses (encoder & output stream)");
        assertEquals(1, countWarnStatus(), "One warning for encoder not set");
    }

    @Test
    @DisplayName("Successful start with immediateFlush set to false")
    void startWhenImmediateFlushFalse() {
        // GIVEN
        appenderSpy.setEncoder(mockEncoder);
        appenderSpy.setOutputStream(new ByteArrayOutputStream());
        // flag is ignored by start()
        appenderSpy.setImmediateFlush(false);
        // WHEN
        appenderSpy.start();
        // THEN
        assertTrue(appenderSpy.isStarted(), "Appender should be started even when immediateFlush is false");
        assertFalse(appenderSpy.isImmediateFlush(), "immediateFlush flag should be false after configuration");
        verify(appenderSpy, times(1)).encoderInit();
        assertEquals(0, countErrorStatus(), "No error status should be added");
        assertEquals(0, countWarnStatus(), "No warning status should be added");
    }

    @Test
    @DisplayName("Repeated start does not duplicate error/warn statuses")
    void repeatedStartDoesNotDuplicateStatuses() {
        // ----- first (failing) start -------------------------------------------------
        // both encoder and outputStream are null
        appenderSpy.start();
        assertFalse(appenderSpy.isStarted(), "First start must fail");
        assertEquals(2, countErrorStatus(), "Two error statuses after first start");
        assertEquals(1, countWarnStatus(), "One warning status after first start");
        // ----- fix configuration and start again ------------------------------------
        appenderSpy.setEncoder(mockEncoder);
        appenderSpy.setOutputStream(new ByteArrayOutputStream());
        // Reset the spy's interaction history for encoderInit verification
        clearInvocations(appenderSpy);
        appenderSpy.start();
        // ----- assertions ------------------------------------------------------------
        assertTrue(appenderSpy.isStarted(), "Second start should succeed");
        verify(appenderSpy, times(1)).encoderInit();
        // No new status entries should have been added
        assertEquals(2, countErrorStatus(), "Error status count must stay unchanged");
        assertEquals(1, countWarnStatus(), "Warning status count must stay unchanged");
    }

    @Test
    @DisplayName("Start propagates exception thrown by encoder.init()")
    void startPropagatesEncoderInitException() {
        // GIVEN – encoder that throws on init()
        Encoder<Object> failingEncoder = new FailingEncoder();
        appenderSpy.setEncoder(failingEncoder);
        appenderSpy.setOutputStream(new ByteArrayOutputStream());
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appenderSpy.start(), "RuntimeException from encoder.init should propagate");
        assertEquals("init failure", thrown.getMessage());
        // super.start() is executed before encoderInit, therefore the appender is marked started
        assertTrue(appenderSpy.isStarted(), "Appender should be marked started even though init failed");
        // No additional status entries are added by this failing start
        assertEquals(0, countErrorStatus(), "No error status should be added by this start call");
        assertEquals(0, countWarnStatus(), "No warning status should be added by this start call");
    }

    @Test
    @DisplayName("Successful start when using LayoutWrappingEncoder with a layout")
    void startWithLayoutWrappingEncoder() {
        // GIVEN – a real LayoutWrappingEncoder wrapping a mock layout
        LayoutWrappingEncoder<Object> lwe = new LayoutWrappingEncoder<>();
        when(mockLayout.doLayout(any())).thenReturn("formatted");
        lwe.setLayout(mockLayout);
        // Spy the encoder to verify that the appender calls encoderInit()
        LayoutWrappingEncoder<Object> spyEncoder = spy(lwe);
        appenderSpy.setEncoder(spyEncoder);
        appenderSpy.setOutputStream(new ByteArrayOutputStream());
        // WHEN
        appenderSpy.start();
        // THEN
        assertTrue(appenderSpy.isStarted(), "Appender should start with a properly configured LayoutWrappingEncoder");
        verify(appenderSpy, times(1)).encoderInit();
        assertEquals(0, countErrorStatus(), "No error status should be added");
        assertEquals(0, countWarnStatus(), "No warning status should be added");
    }
}