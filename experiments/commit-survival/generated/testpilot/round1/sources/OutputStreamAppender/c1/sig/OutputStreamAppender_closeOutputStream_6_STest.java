package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for the protected {@code closeOutputStream()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_closeOutputStream_6_STest {

    @Test
    public void testCloseOutputStream() throws Exception {
        // ---------- scenario 1: normal close ----------
        // create a mock OutputStream that should be closed without trouble
        OutputStream normalStream = Mockito.mock(OutputStream.class);
        OutputStreamAppender<Object> appender1 = new OutputStreamAppender<>();
        // set a minimal context (required by AppenderBase)
        ContextBase ctx1 = new ContextBase();
        ctx1.setStatusManager(new SimpleStatusManager());
        appender1.setContext(ctx1);
        // inject the mock stream
        appender1.setOutputStream(normalStream);

        // invoke the protected method via reflection
        Method closeMethod = OutputStreamAppender.class.getDeclaredMethod("closeOutputStream");
        closeMethod.setAccessible(true);
        closeMethod.invoke(appender1);

        // verify that close() was called exactly once
        Mockito.verify(normalStream, Mockito.times(1)).close();

        // ---------- scenario 2: IOException while closing ----------
        // mock an OutputStream that throws IOException on close()
        OutputStream failingStream = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(failingStream).close();

        OutputStreamAppender<Object> appender2 = new OutputStreamAppender<>();
        SimpleStatusManager statusManager = new SimpleStatusManager();
        ContextBase ctx2 = new ContextBase();
        ctx2.setStatusManager(statusManager);
        appender2.setContext(ctx2);
        appender2.setOutputStream(failingStream);

        // invoke closeOutputStream again (still via reflection)
        closeMethod.invoke(appender2);

        // verify that close() was attempted
        Mockito.verify(failingStream, Mockito.times(1)).close();

        // the appender should have recorded an ErrorStatus
        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertThat("At least one status should be recorded", statusList, Matchers.hasSize(Matchers.greaterThanOrEqualTo(1)));
        // find an ErrorStatus with the expected message fragment
        boolean foundError = statusList.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Failed to close output stream"));
        assertTrue("ErrorStatus with appropriate message should be present", foundError);
    }
}
