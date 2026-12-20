import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.OutputStreamAppender;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_start_Test {

    private Context context;

    /**
     * Helper subclass that records whether {@code encoderInit()} has been
     * invoked and can be configured to throw exceptions.
     */
    static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {

        boolean encoderInitCalled = false;

        RuntimeException encoderInitRuntimeException = null;

        IOException encoderInitCheckedException = null;

//         @Override
//         protected void encoderInit() throws Exception {
//             // matches the superclass signature
//             encoderInitCalled = true;
//             if (encoderInitRuntimeException != null) {
//                 throw encoderInitRuntimeException;
//             }
//             if (encoderInitCheckedException != null) {
//                 // The real method signature does not declare IOException, but we
//                 // simulate the behaviour by wrapping it in a RuntimeException.
//                 throw new RuntimeException(encoderInitCheckedException);
//             }
//             // No‑op for the happy path
//         }
    }

    /**
     * Subclass that deliberately fails in the {@code start()} implementation
     * after the validation logic has succeeded.
     */
    static class SuperStartFailingAppender<E> extends TestableOutputStreamAppender<E> {

        @Override
        public void start() {
            // Perform the same validation logic as the original start()
            // method (copied from OutputStreamAppender.start()).
            int errors = 0;
            if (this.encoder == null) {
                addStatus(new ErrorStatus(("No encoder set for the appender named \"" + name) + "\".", this));
                errors++;
            }
            if (getOutputStream() == null) {
                // use accessor because the field is private
                addStatus(new ErrorStatus(("No output stream set for the appender named \"" + name) + "\".", this));
                errors++;
            }
            if (encoder == null) {
                addWarn("Encoder has not been set. Cannot invoke its init method.");
                errors++;
            }
            if (errors == 0) {
                // Simulate failure in the superclass start()
                throw new RuntimeException("super.start failure");
            }
            // If there were errors we would not reach here.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
    }

    /**
     * Utility to fetch the textual representation of all Status objects
     * attached to the appender.
     */
    private List<String> getStatusMessages(OutputStreamAppender<?> appender) {
        return appender.getStatusManager().getCopyOfStatusList().stream().map(Status::getMessage).collect(Collectors.toList());
    }

    @Test
    void startFailsWhenEncoderIsNull() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        OutputStream os = new ByteArrayOutputStream();
        appender.setOutputStream(os);
        // Encoder deliberately left null
        // Act
        appender.start();
        // Assert
        assertFalse(appender.isStarted(), "Appender should not be started when encoder is null");
        assertFalse(appender.encoderInitCalled, "encoderInit must not be called when start fails");
    }

    @Test
    void startFailsWhenOutputStreamIsNull() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        appender.setEncoder(encoder);
        // OutputStream deliberately left null
        // Act
        appender.start();
        // Assert
        assertFalse(appender.isStarted(), "Appender should not be started when output stream is null");
        assertFalse(appender.encoderInitCalled, "encoderInit must not be called when start fails");
    }

    @Test
    void startSucceedsWhenEncoderAndOutputStreamAreSet() {
        // Arrange
        TestableOutputStreamAppender<Object> realAppender = new TestableOutputStreamAppender<>();
        realAppender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        realAppender.setEncoder(encoder);
        OutputStream os = new ByteArrayOutputStream();
        realAppender.setOutputStream(os);
        // Spy to verify that the superclass start() is invoked exactly once.
        TestableOutputStreamAppender<Object> appender = spy(realAppender);
        // Act
        appender.start();
        // Assert
        assertTrue(appender.isStarted(), "Appender should be started when both encoder and output stream are provided");
        assertTrue(appender.encoderInitCalled, "encoderInit must be called during a successful start");
        // No error or warning statuses should have been added.
        List<String> msgs = getStatusMessages(appender);
        assertTrue(msgs.isEmpty(), "No status messages should be present on successful start");
        // Verify that the start() method was indeed called once.
        verify(appender, times(1)).start();
    }

    /* -------------------------------------------------------------
     Missing encoder
    -------------------------------------------------------------
     */
    @Test
    void startFailsWhenEncoderIsNull_outputStreamSet() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        OutputStream os = new ByteArrayOutputStream();
        appender.setOutputStream(os);
        // Encoder deliberately left null
        // Act
        appender.start();
        // Assert
        assertFalse(appender.isStarted(), "Appender should not be started when encoder is null");
        assertFalse(appender.encoderInitCalled, "encoderInit must not be called when start fails");
        List<String> msgs = getStatusMessages(appender);
        // Expect one ErrorStatus (missing encoder) and one WarnStatus (encoder not set)
        long errorCount = msgs.stream().filter(m -> m.contains("No encoder set")).count();
        long warnCount = msgs.stream().filter(m -> m.contains("Encoder has not been set")).count();
        assertEquals(1, errorCount, "Exactly one error status about missing encoder expected");
        assertEquals(1, warnCount, "Exactly one warn status about missing encoder expected");
    }

    /* -------------------------------------------------------------
     Missing output stream
    -------------------------------------------------------------
     */
    @Test
    void startFailsWhenOutputStreamIsNull_encoderSet() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        appender.setEncoder(encoder);
        // OutputStream deliberately left null
        // Act
        appender.start();
        // Assert
        assertFalse(appender.isStarted(), "Appender should not be started when output stream is null");
        assertFalse(appender.encoderInitCalled, "encoderInit must not be called when start fails");
        List<String> msgs = getStatusMessages(appender);
        long errorCount = msgs.stream().filter(m -> m.contains("No output stream set")).count();
        long warnCount = msgs.stream().filter(m -> m.contains("Encoder has not been set")).count();
        assertEquals(1, errorCount, "Exactly one error status about missing output stream expected");
        assertEquals(0, warnCount, "No warn status about encoder should be present");
    }

    /* -------------------------------------------------------------
     Both missing
    -------------------------------------------------------------
     */
    @Test
    void startFailsWhenBothEncoderAndOutputStreamAreNull() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        // Neither encoder nor output stream is set
        // Act
        appender.start();
        // Assert
        assertFalse(appender.isStarted(), "Appender should not be started when both encoder and output stream are null");
        assertFalse(appender.encoderInitCalled, "encoderInit must not be called when start fails");
        List<String> msgs = getStatusMessages(appender);
        long errorCount = msgs.stream().filter(m -> m.contains("No encoder set") || m.contains("No output stream set")).count();
        long warnCount = msgs.stream().filter(m -> m.contains("Encoder has not been set")).count();
        assertEquals(2, errorCount, "Two error statuses (encoder & output stream) expected");
        assertEquals(1, warnCount, "One warn status about missing encoder expected");
    }

    /* -------------------------------------------------------------
     encoderInit throws unchecked exception
    -------------------------------------------------------------
     */
    @Test
    void startWhenEncoderInitThrowsUncheckedException() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        appender.setEncoder(encoder);
        appender.setOutputStream(new ByteArrayOutputStream());
        // Configure encoderInit to throw a RuntimeException
        appender.encoderInitRuntimeException = new IllegalStateException("boom");
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, appender::start, "Unchecked exception from encoderInit should propagate");
        assertEquals("boom", thrown.getMessage());
        // Even though encoderInit failed, super.start() has already been called,
        // therefore the appender is considered started.
        assertTrue(appender.isStarted(), "Appender should be marked as started because super.start() succeeded before the exception");
    }

    /* -------------------------------------------------------------
     encoderInit throws checked exception (simulated)
    -------------------------------------------------------------
     */
    @Test
    void startWhenEncoderInitThrowsCheckedException() {
        // Arrange
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        appender.setEncoder(encoder);
        appender.setOutputStream(new ByteArrayOutputStream());
        // Simulate a checked IOException wrapped in RuntimeException
        appender.encoderInitCheckedException = new IOException("IO failure");
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, appender::start, "Checked exception from encoderInit should be wrapped and propagated");
        assertTrue(thrown.getCause() instanceof IOException, "Root cause should be the original IOException");
        assertTrue(appender.isStarted(), "Appender should be started because super.start() succeeded before the exception");
    }

    /* -------------------------------------------------------------
     super.start throws exception
    -------------------------------------------------------------
     */
    @Test
    void startWhenSuperStartThrowsException() {
        // Arrange
        SuperStartFailingAppender<Object> appender = new SuperStartFailingAppender<>();
        appender.setContext(context);
        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = mock(Encoder.class);
        appender.setEncoder(encoder);
        appender.setOutputStream(new ByteArrayOutputStream());
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, appender::start, "Exception from super.start() should propagate");
        assertEquals("super.start failure", thrown.getMessage());
        assertFalse(appender.isStarted(), "Appender should not be marked as started because super.start() failed");
    }
}