package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#encoderInit()}.
 */
public class OutputStreamAppender_encoderInit_9_SBTest {

    /**
     * A thin concrete subclass that exposes the protected members we need for the test.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        // expose a way to set the started flag directly for the test
        public void setStarted(boolean s) {
            this.started = s;
        }

        // expose the started flag for assertions
        public boolean isStartedFlag() {
            return this.started;
        }

        // expose encoderInit for the test
        public void invokeEncoderInit() {
            super.encoderInit();
        }
    }

    @Test
    public void testEncoderInit() throws Exception {
        // ----- successful initialization -------------------------------------------------
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        byte[] header = new byte[]{10, 20, 30};

        Mockito.when(mockEncoder.headerBytes()).thenReturn(header);

        TestAppender appender = new TestAppender();
        appender.setName("testAppender");
        // use the public setters provided by OutputStreamAppender
        appender.setEncoder(mockEncoder);
        appender.setOutputStream(mockOut);
        appender.setStarted(true); // simulate that the appender has already been started

        // invoke the method under test
        appender.invokeEncoderInit();

        // verify that the header was written to the output stream
        Mockito.verify(mockOut).write(header);
        // the appender should still be marked as started
        assertTrue(appender.isStartedFlag());

        // no error status should have been added
        assertThat(appender.getStatusManager().getCopyOfStatusList(), is(empty()));

        // ----- failure during write ----------------------------------------------------
        // make the output stream throw an IOException when write is called
        Mockito.reset(mockOut);
        Mockito.doThrow(new IOException("boom")).when(mockOut).write(Mockito.any(byte[].class));

        // reset the started flag to true before the failing call
        appender.setStarted(true);

        // invoke again – this time it should handle the IOException
        appender.invokeEncoderInit();

        // the appender must have been stopped
        assertFalse(appender.isStartedFlag());

        // an ErrorStatus with the expected message must have been added
        assertThat(appender.getStatusManager().getCopyOfStatusList(), hasItem(
                allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("Failed to initialize encoder for appender named [testAppender]"))
                )
        ));
    }
}
