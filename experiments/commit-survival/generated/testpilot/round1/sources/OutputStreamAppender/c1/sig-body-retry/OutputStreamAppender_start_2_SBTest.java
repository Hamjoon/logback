package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SBTest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Failure case – both encoder and outputStream are null
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderFail = new OutputStreamAppender<>();
        appenderFail.setName("FAIL_APPENDER");
        // Provide a Context so that a StatusManager is created
        appenderFail.setContext(new ContextBase());
        // encoder and outputStream are left null on purpose
        appenderFail.start();

        // The appender must not be started
        assertFalse("Appender should not be started when required components are missing",
                appenderFail.isStarted());

        // Two error statuses must have been added
        StatusManager smFail = appenderFail.getStatusManager();
        assertNotNull("StatusManager should be non‑null after start()", smFail);
        List<Status> statusListFail = smFail.getCopyOfStatusList();
        assertThat("Exactly two error statuses expected", statusListFail, Matchers.hasSize(2));
        assertThat(statusListFail.get(0), Matchers.instanceOf(ErrorStatus.class));
        assertThat(statusListFail.get(1), Matchers.instanceOf(ErrorStatus.class));
        assertThat(statusListFail.get(0).getMessage(),
                Matchers.containsString("No encoder set for the appender named"));
        assertThat(statusListFail.get(1).getMessage(),
                Matchers.containsString("No output stream set for the appender named"));

        // -------------------------------------------------
        // 2. Success case – encoder and outputStream are provided
        // -------------------------------------------------
        OutputStreamAppender<Object> appenderSuccess = new OutputStreamAppender<>();
        appenderSuccess.setName("SUCCESS_APPENDER");
        // Provide a Context so that a StatusManager is created
        appenderSuccess.setContext(new ContextBase());

        // Mock encoder – we only need a non‑null instance
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);
        appenderSuccess.setEncoder(mockEncoder);

        // Real output stream (could also be a mock)
        OutputStream os = new ByteArrayOutputStream();
        appenderSuccess.setOutputStream(os);

        // Start the appender
        appenderSuccess.start();

        // The appender must be started
        assertTrue("Appender should be started when encoder and outputStream are set",
                appenderSuccess.isStarted());

        // No error statuses should have been added
        StatusManager smSuccess = appenderSuccess.getStatusManager();
        assertNotNull("StatusManager should be non‑null after start()", smSuccess);
        List<Status> statusListSuccess = smSuccess.getCopyOfStatusList();
        assertThat("No error statuses expected on successful start", statusListSuccess, Matchers.empty());
    }
}
