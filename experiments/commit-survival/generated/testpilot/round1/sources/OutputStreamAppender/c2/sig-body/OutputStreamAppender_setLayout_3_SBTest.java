package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppender_setLayout_3_SBTest {

    @Test
    public void testSetLayout() {
        // ----- arrange -------------------------------------------------------
        // a minimal concrete OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            @Override
            protected OutputStream getOutputStream() {
                return new ByteArrayOutputStream();
            }
        };

        // set up a context with a SimpleStatusManager to capture warnings
        ContextBase context = new ContextBase();
        SimpleStatusManager statusManager = new SimpleStatusManager();
        context.setStatusManager(statusManager);
        appender.setContext(context);

        // mock a Layout
        @SuppressWarnings("unchecked")
        Layout<DeferredProcessingAware> layout = Mockito.mock(Layout.class);

        // ----- act -----------------------------------------------------------
        appender.setLayout(layout);

        // ----- assert ---------------------------------------------------------
        // 1. the encoder must be a LayoutWrappingEncoder wrapping the supplied layout
        Encoder<DeferredProcessingAware> encoder = appender.getEncoder();
        assertNotNull("Encoder should not be null after setLayout", encoder);
        assertTrue("Encoder should be a LayoutWrappingEncoder",
                encoder instanceof LayoutWrappingEncoder);
        @SuppressWarnings("unchecked")
        LayoutWrappingEncoder<DeferredProcessingAware> lwe =
                (LayoutWrappingEncoder<DeferredProcessingAware>) encoder;
        assertSame("LayoutWrappingEncoder should contain the layout passed to setLayout",
                layout, lwe.getLayout());

        // 2. three warning statuses must have been added
        List<Status> statusList = statusManager.getCopyOfStatusList();
        assertEquals("Exactly three status entries expected", 3, statusList.size());
        for (int i = 0; i < 3; i++) {
            Status s = statusList.get(i);
            assertEquals("Status level should be WARN", Status.WARN, s.getLevel());
        }
        // verify the messages contain the expected substrings
        assertTrue(statusList.get(0).getMessage().contains("no longer admits a layout"));
        assertTrue(statusList.get(1).getMessage().contains("wrapping your layout in LayoutWrappingEncoder"));
        assertTrue(statusList.get(2).getMessage().contains("CODES_URL"));
    }
}
