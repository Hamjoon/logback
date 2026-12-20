package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OutputStreamAppender_start_2_SBTest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Scenario 1 – neither encoder nor output stream is set.
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender1 = new OutputStreamAppender<>();
        appender1.setName("appender1");
        // provide a context so that a StatusManager is available
        appender1.setContext(new ContextBase());
        appender1.start();

        assertFalse("Appender should not be started when both encoder and outputStream are missing",
                appender1.isStarted());

        List<Status> statusList1 = appender1.getStatusManager().getCopyOfStatusList();
        assertThat(statusList1, hasSize(2));
        assertThat(statusList1.get(0).getMessage(), containsString("No encoder set"));
        assertThat(statusList1.get(1).getMessage(), containsString("No output stream set"));
        assertThat(statusList1.get(0), instanceOf(ErrorStatus.class));
        assertThat(statusList1.get(1), instanceOf(ErrorStatus.class));

        // -----------------------------------------------------------------
        // Scenario 2 – only encoder is set.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        OutputStreamAppender<Object> appender2 = new OutputStreamAppender<>();
        appender2.setName("appender2");
        appender2.setContext(new ContextBase());
        appender2.setEncoder(mockEncoder);
        appender2.start();

        assertFalse("Appender should not be started when outputStream is missing",
                appender2.isStarted());

        List<Status> statusList2 = appender2.getStatusManager().getCopyOfStatusList();
        assertThat(statusList2, hasSize(1));
        assertThat(statusList2.get(0).getMessage(), containsString("No output stream set"));
        assertThat(statusList2.get(0), instanceOf(ErrorStatus.class));

        // -----------------------------------------------------------------
        // Scenario 3 – both encoder and output stream are set.
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender3 = new OutputStreamAppender<>();
        appender3.setName("appender3");
        appender3.setContext(new ContextBase());
        appender3.setEncoder(mockEncoder);
        appender3.setOutputStream(new ByteArrayOutputStream());
        appender3.start();

        assertTrue("Appender should be started when both encoder and outputStream are present",
                appender3.isStarted());

        List<Status> statusList3 = appender3.getStatusManager().getCopyOfStatusList();
        assertThat("No error statuses should be recorded when start succeeds", statusList3, empty());
    }
}
