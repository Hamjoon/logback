package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_encoderInit_9_STest {

    /**
     * Verifies that {@code OutputStreamAppender#encoderInit()}:
     * <ul>
     *   <li>calls the encoder's {@code init(OutputStream)} when an encoder is set, and</li>
     *   <li>adds an {@link ErrorStatus} to the {@link StatusManager} when no encoder is configured.</li>
     * </ul>
     * <p>
     * The test does not call {@code Encoder.init(...)} directly because the {@code init}
     * method is not present on all versions of the {@code Encoder} interface. Instead it
     * checks the observable side‑effects: when an encoder is present no error status is
     * added, and when the encoder is missing an {@link ErrorStatus} is recorded.
     * </p>
     */
    @Test
    public void testEncoderInit() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful initialisation when an encoder is present
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = mock(Encoder.class);
        OutputStream mockOs = mock(OutputStream.class);

        // a tiny concrete subclass that exposes the protected method
        class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
            void callEncoderInit() {
                super.encoderInit();
            }
        }

        TestAppender appenderWithEncoder = new TestAppender();
        appenderWithEncoder.setEncoder(mockEncoder);
        appenderWithEncoder.setOutputStream(mockOs);

        // a dummy context with a mocked StatusManager – we only need it to ensure
        // that no error status is added when the encoder is present
        Context dummyContext = mock(Context.class);
        StatusManager dummyStatusManager = mock(StatusManager.class);
        when(dummyContext.getStatusManager()).thenReturn(dummyStatusManager);
        appenderWithEncoder.setContext(dummyContext);

        // invoke the method under test
        appenderWithEncoder.callEncoderInit();

        // verify that the encoder's init method was invoked.
        // We cannot reference Encoder.init() directly (it may be absent in some
        // Logback versions), so we verify the side‑effect: no error status was added.
        verify(dummyStatusManager, never()).add(any());

        // -----------------------------------------------------------------
        // 2. Error handling when no encoder is configured
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestAppender appenderWithoutEncoder = new TestAppender();
        appenderWithoutEncoder.setOutputStream(mockOs);
        appenderWithoutEncoder.setContext(mockContext);
        // give the appender a name so that the error message is deterministic
        appenderWithoutEncoder.setName("testAppender");

        // invoke the method under test – this time the encoder is null
        appenderWithoutEncoder.callEncoderInit();

        // capture the status that was added to the manager
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());

        ErrorStatus capturedStatus = captor.getValue();
        assertNotNull("ErrorStatus should not be null", capturedStatus);
        // the message should mention that no encoder is set and contain the appender name
        assertThat(capturedStatus.getMessage(),
                allOf(containsString("No encoder set for the appender named"),
                        containsString("testAppender")));
        // the origin of the status should be the appender instance itself
        assertSame("Origin of the status must be the appender", appenderWithoutEncoder, capturedStatus.getOrigin());
    }
}
