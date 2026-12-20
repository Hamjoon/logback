package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 * The test covers three situations in a single @Test method:
 * <ul>
 *   <li>Both encoder and output stream are set – the appender should start.</li>
 *   <li>Encoder is missing – the appender must not start and an {@link ErrorStatus}
 *       about the missing encoder must be recorded.</li>
 *   <li>Output stream is missing – the appender must not start and an {@link ErrorStatus}
 *       about the missing output stream must be recorded.</li>
 * </ul>
 */
public class OutputStreamAppender_start_2_SBDTest {

    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // 1. Both encoder and output stream are present → appender starts
        // --------------------------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderAllSet =
                new OutputStreamAppender<>();
        appenderAllSet.setContext(new ContextBase());
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appenderAllSet.setEncoder(mockEncoder);
        appenderAllSet.setOutputStream(new ByteArrayOutputStream());

        appenderAllSet.start();

        assertTrue("Appender should be started when encoder and output stream are set",
                appenderAllSet.isStarted());

        List<Status> statusListAllSet = appenderAllSet.getStatusManager().getCopyOfStatusList();
        assertThat("No error status should be added when everything is correct",
                statusListAllSet, not(hasItem(instanceOf(ErrorStatus.class))));

        // --------------------------------------------------------------------
        // 2. Encoder missing → appender must NOT start, error about encoder added
        // --------------------------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderNoEncoder =
                new OutputStreamAppender<>();
        appenderNoEncoder.setContext(new ContextBase());
        appenderNoEncoder.setOutputStream(new ByteArrayOutputStream());

        appenderNoEncoder.start();

        assertFalse("Appender must not start when encoder is missing",
                appenderNoEncoder.isStarted());

        List<Status> statusListNoEncoder = appenderNoEncoder.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus about missing encoder must be present",
                statusListNoEncoder,
                hasItem(allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("No encoder set"))
                )));

        // --------------------------------------------------------------------
        // 3. Output stream missing → appender must NOT start, error about stream added
        // --------------------------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> appenderNoStream =
                new OutputStreamAppender<>();
        appenderNoStream.setContext(new ContextBase());
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder2 = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appenderNoStream.setEncoder(mockEncoder2);

        appenderNoStream.start();

        assertFalse("Appender must not start when output stream is missing",
                appenderNoStream.isStarted());

        List<Status> statusListNoStream = appenderNoStream.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus about missing output stream must be present",
                statusListNoStream,
                hasItem(allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("No output stream set"))
                )));
    }
}
