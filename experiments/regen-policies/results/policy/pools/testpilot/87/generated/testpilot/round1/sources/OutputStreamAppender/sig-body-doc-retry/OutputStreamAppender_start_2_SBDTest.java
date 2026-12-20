package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SBDTest {

    @Test
    public void testStart() {
        // Arrange – create the appender and its required collaborators
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        appender.setContext(new ContextBase());          // provides a StatusManager
        appender.setName("TEST-APPENDER");

        @SuppressWarnings("unchecked")
        Encoder<Object> encoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        // the encoder's start() method is no longer invoked directly; we only need
        // to make sure that the headerBytes() call does not cause NPE.
        Mockito.doNothing().when(encoder).start();
        Mockito.when(encoder.headerBytes()).thenReturn(new byte[0]);

        appender.setEncoder(encoder);
        appender.setOutputStream(new ByteArrayOutputStream());

        // Act – start the appender
        appender.start();

        // Assert – the appender should be started
        assertTrue("Appender should be started", appender.isStarted());

        // The encoder's headerBytes() method must have been called (start() is no longer called)
        Mockito.verify(encoder, Mockito.times(1)).headerBytes();

        // No ErrorStatus objects should have been added to the status manager
        assertThat(
                "No error status should be present",
                appender.getStatusManager().getCopyOfStatusList(),
                Matchers.not(Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)))
        );
    }
}
