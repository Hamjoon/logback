package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class OutputStreamAppender_start_2_SDTest {

    @Test
    public void testStart() {
        // ---------- SUCCESSFUL START ----------
        OutputStreamAppender<String> goodAppender = new OutputStreamAppender<>();
        ContextBase context = new ContextBase();
        goodAppender.setContext(context);

        // provide a real output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        goodAppender.setOutputStream(baos);

        // mock a working encoder
        @SuppressWarnings("unchecked")
        Encoder<String> encoder = (Encoder<String>) Mockito.mock(Encoder.class);
        // make the mock behave like a started encoder after start() is called
        Mockito.doAnswer(invocation -> {
            // after start() we want isStarted() to return true
            Mockito.when(encoder.isStarted()).thenReturn(true);
            return null;
        }).when(encoder).start();
        Mockito.doNothing().when(encoder).close();

        goodAppender.setEncoder(encoder);

        // invoke start()
        goodAppender.start();

        // verify that the appender is started and the encoder was started
        assertTrue("Appender should be started when all required fields are set", goodAppender.isStarted());
        Mockito.verify(encoder, Mockito.times(1)).start();

        // ---------- FAILURE DUE TO MISSING OUTPUTSTREAM ----------
        OutputStreamAppender<String> badAppender = new OutputStreamAppender<>();
        ContextBase badContext = new ContextBase();
        badAppender.setContext(badContext);

        // encoder is present, but outputStream is NOT set
        @SuppressWarnings("unchecked")
        Encoder<String> encoder2 = (Encoder<String>) Mockito.mock(Encoder.class);
        Mockito.doNothing().when(encoder2).start();
        Mockito.when(encoder2.isStarted()).thenReturn(true);
        badAppender.setEncoder(encoder2);

        // invoke start()
        badAppender.start();

        // appender must NOT be started
        assertFalse("Appender must not start when outputStream is missing", badAppender.isStarted());

        // an ErrorStatus with an appropriate message must have been added to the context
        StatusManager sm = badContext.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        assertThat("An ErrorStatus should be present", statusList, hasItem(instanceOf(ErrorStatus.class)));
        assertThat("ErrorStatus message should mention missing output stream",
                statusList,
                hasItem(hasProperty("message", containsString("No output stream set for the appender"))));
    }
}
