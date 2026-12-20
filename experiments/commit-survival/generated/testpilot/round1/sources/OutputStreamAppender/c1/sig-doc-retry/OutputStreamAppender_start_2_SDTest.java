package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class OutputStreamAppender_start_2_SDTest {

    @Test
    public void testStart() {
        // ---------- successful start ----------
        // set up context
        ContextBase context = new ContextBase();

        // create appender and configure it
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setContext(context);
        appender.setName("SUCCESS");

        // mock dependencies
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);

        appender.setOutputStream(mockOs);
        appender.setEncoder(mockEncoder);

        // invoke start
        appender.start();

        // verify that the appender is started and encoder was initialised (start() is the public method)
        assertTrue("Appender should be started when all required fields are set", appender.isStarted());
        Mockito.verify(mockEncoder, Mockito.times(1)).start();

        // there must be no error status recorded
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertThat("No error status should be present on successful start", statusList,
                not(hasItem(instanceOf(ErrorStatus.class))));

        // ---------- failure start (missing output stream) ----------
        ContextBase ctxMissingOs = new ContextBase();
        OutputStreamAppender<DeferredProcessingAware> appenderMissingOs = new OutputStreamAppender<>();
        appenderMissingOs.setContext(ctxMissingOs);
        appenderMissingOs.setName("MISSING_OS");
        // encoder is present, output stream is NOT set
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder2 = (Encoder<DeferredProcessingAware>) Mockito.mock(Encoder.class);
        appenderMissingOs.setEncoder(mockEncoder2);

        // invoke start
        appenderMissingOs.start();

        // appender must NOT be started
        assertFalse("Appender must not start when output stream is missing", appenderMissingOs.isStarted());

        // an ErrorStatus with appropriate message must be recorded
        List<Status> errorStatusList = ctxMissingOs.getStatusManager().getCopyOfStatusList();
        assertThat("An error status should be present when output stream is missing",
                errorStatusList, hasItem(allOf(
                        instanceOf(ErrorStatus.class),
                        hasProperty("message", containsString("No output stream set"))
                )));
    }
}
