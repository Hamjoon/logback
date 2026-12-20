package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link OutputStreamAppender#start()} method.
 */
public class OutputStreamAppender_start_2_SBTest {

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) Happy path – encoder and output stream are set.
        // -------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> goodAppender = new OutputStreamAppender<DeferredProcessingAware>() {};
        goodAppender.setContext(new ContextBase());
        goodAppender.setName("GOOD");

        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> mockEncoder = Mockito.mock(Encoder.class);
        OutputStream mockStream = Mockito.mock(OutputStream.class);

        goodAppender.setEncoder(mockEncoder);
        goodAppender.setOutputStream(mockStream);

        goodAppender.start();

        // appender should be started
        assertTrue("Appender should be started when no configuration errors exist", goodAppender.isStarted());
        // encoder.start() should have been invoked by encoderInit()
        Mockito.verify(mockEncoder, Mockito.times(1)).start();
        // no error status should have been added
        List<Status> goodStatuses = goodAppender.getStatusManager().getCopyOfStatusList();
        assertThat(goodStatuses, hasSize(0));

        // -------------------------------------------------
        // 2) Error path – encoder is missing.
        // -------------------------------------------------
        OutputStreamAppender<DeferredProcessingAware> badAppender = new OutputStreamAppender<DeferredProcessingAware>() {};
        badAppender.setContext(new ContextBase());
        badAppender.setName("BAD");
        // only output stream is set, encoder left null
        badAppender.setOutputStream(mockStream);

        badAppender.start();

        // appender must NOT be started
        assertFalse("Appender must not start when encoder is missing", badAppender.isStarted());
        // an ErrorStatus about the missing encoder should be present
        List<Status> badStatuses = badAppender.getStatusManager().getCopyOfStatusList();
        assertThat(badStatuses, not(empty()));
        assertThat(badStatuses, hasItem(instanceOf(ErrorStatus.class)));
        // the error message should contain the appender name
        boolean messageContainsName = badStatuses.stream()
                .anyMatch(s -> s.getMessage().contains("BAD"));
        assertTrue("Error message should reference the appender name", messageContainsName);
    }
}
