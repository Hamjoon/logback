package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_encoderClose_Test {

    private OutputStreamAppender<Object> appender;

    private Context context;

    @Mock
    private Encoder<Object> encoderMock;

    @Mock
    private OutputStream outputStreamMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context and appender for every test.
        context = new ContextBase();
        appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setEncoder(encoderMock);
        appender.setOutputStream(outputStreamMock);
        // Start the appender so that the internal 'started' flag is true.
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started before each test");
        // Reset mocks to discard any interactions that happened during start()
        // (e.g., encoderInit). This ensures tests that expect no interactions
        // see a clean slate.
        reset(encoderMock, outputStreamMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test.
        appender.stop();
    }

    /**
     * Supplies a few different footer byte arrays for the parameterized test.
     */
    private static Stream<byte[]> footerProvider() {
        return Stream.of(// simple ASCII
        "AB".getBytes(StandardCharsets.UTF_8), // binary data
        new byte[] { 0x00, 0x01, 0x7F, (byte) 0xFF }, // multibyte UTF‑8 characters
        "©®™".getBytes(StandardCharsets.UTF_8));
    }

    /**
     * When both encoder and outputStream are present, encoderClose() must obtain the
     * footer bytes from the encoder and write them to the output stream.
     */
    @Test
    void encoderClose_writesFooterBytes() throws IOException {
        byte[] footer = "footer".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.footerBytes()).thenReturn(footer);
        // invoke the method under test
        appender.encoderClose();
        // verify interactions
        verify(encoderMock, times(1)).footerBytes();
        verify(outputStreamMock, times(1)).write(footer);
        // the appender should remain started
        assertTrue(appender.isStarted());
    }

    /**
     * If the encoder is null, encoderClose() must do nothing.
     */
    @Test
    void encoderClose_noEncoderDoesNothing() {
        appender.setEncoder(null);
        // no exception should be thrown
        appender.encoderClose();
        // encoder mock should not be interacted with and output stream should stay untouched
        verifyNoInteractions(encoderMock, outputStreamMock);
        assertTrue(appender.isStarted());
    }

    /**
     * If the output stream is null, encoderClose() must do nothing.
     */
    @Test
    void encoderClose_noOutputStreamDoesNothing() {
        appender.setOutputStream(null);
        appender.encoderClose();
        // Encoder should not be called because there is no stream to write to.
        verifyNoInteractions(encoderMock);
        assertTrue(appender.isStarted(), "Appender should stay started when output stream is null");
    }

    /**
     * When writing the footer throws an IOException, the appender must be marked
     * as not started and an ErrorStatus must be added to the status manager.
     */
    @Test
    void encoderClose_ioExceptionHandled() throws IOException {
        // Arrange: encoder returns a known footer.
        byte[] footer = "footer".getBytes(StandardCharsets.UTF_8);
        when(encoderMock.footerBytes()).thenReturn(footer);
        // Simulate an IOException when the appender tries to write the footer.
        doThrow(new IOException("boom")).when(outputStreamMock).write(footer);
        // Act: invoke the method – the exception is handled internally.
        appender.encoderClose();
        // Assert: the appender is stopped.
        assertFalse(appender.isStarted(), "Appender should be stopped after IOException");
        // An ErrorStatus with the expected message must be present.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean errorFound = statusList.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains("Failed to write footer"));
        assertTrue(errorFound, "ErrorStatus with footer‑write failure should be recorded");
    }

    /**
     * Parameterized test that verifies {@code encoderClose()} writes the footer
     * bytes returned by the encoder to the output stream and leaves the appender
     * in the started state. The test is executed for several distinct byte
     * arrays to demonstrate that any footer is handled correctly.
     */
    @ParameterizedTest
    @MethodSource("footerProvider")
    void encoderClose_writesFooterBytes_normalFlow(byte[] footer) throws IOException {
        // Arrange: encoder returns the supplied footer bytes.
        when(encoderMock.footerBytes()).thenReturn(footer);
        // Act: invoke the method under test.
        appender.encoderClose();
        // Assert: encoder.footerBytes() is called once.
        verify(encoderMock, times(1)).footerBytes();
        // The output stream must receive exactly the same bytes.
        verify(outputStreamMock, times(1)).write(footer);
        // No error status should be added.
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statusList.stream().noneMatch(s -> s instanceof ErrorStatus), "No ErrorStatus should be recorded on successful write");
        // The appender must remain started.
        assertTrue(appender.isStarted(), "Appender should stay started after successful footer write");
    }
}
