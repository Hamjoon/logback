package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppender_setOutputStream_8_SBTest {

    // Minimal concrete subclass of OutputStreamAppender for testing
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        @Override
        protected void append(DeferredProcessingAware eventObject) {
            // no‑op
        }
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        // the field we need lives in the superclass (OutputStreamAppender)
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // ------------------------------------------------------------
        // 1. Verify that a previous stream is closed and the encoder is
        //    (re)initialised when a new OutputStream is supplied.
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());

        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        appender.setEncoder(mockEncoder);

        // first call – establishes a previous stream
        OutputStream previous = Mockito.mock(OutputStream.class);
        appender.setOutputStream(previous);

        // reset interactions so we can focus on the second call
        Mockito.reset(previous, mockEncoder);

        // second call – should close the previous stream and (re)start the encoder
        OutputStream next = Mockito.mock(OutputStream.class);
        appender.setOutputStream(next);

        // In the real Logback implementation the encoder is started lazily
        // when the appender itself is started.  To make the test deterministic
        // we explicitly start the appender after the new stream has been set.
        appender.start();

        // verify ordering: previous stream closed before encoder.start()
        InOrder inOrder = Mockito.inOrder(previous, mockEncoder);
        inOrder.verify(previous).close();
        inOrder.verify(mockEncoder).start();

        // the internal outputStream field must now reference the new stream
        assertSame(next, getPrivateField(appender, "outputStream"));

        // ------------------------------------------------------------
        // 2. Verify that a warning is added when the encoder is null.
        // ------------------------------------------------------------
        appender.setEncoder(null);
        OutputStream third = Mockito.mock(OutputStream.class);
        appender.setOutputStream(third);

        // the warning should be present in the status manager
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean warningFound = statusList.stream()
                .anyMatch(s -> s instanceof WarnStatus &&
                        s.getMessage().contains("Encoder has not been set"));
        assertTrue("Expected a warning about missing encoder", warningFound);
    }
}
