package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppender_setLayout_3_SBTest {

    /**
     * Simple {@link StatusManager} implementation that records all added {@link Status}
     * objects in a list so that the test can inspect them.
     */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The remaining methods are not needed for this test; provide no‑op implementations.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status, Throwable ex) {}
        @Override public void addInfo(Status status, Throwable ex) {}
        @Override public void addWarn(Status status, Throwable ex) {}
        @Override public void addError(Status status, Throwable ex) {}
        @Override public void add(Status status, Throwable ex, int i) {}
        @Override public void addInfo(Status status, Throwable ex, int i) {}
        @Override public void addWarn(Status status, Throwable ex, int i) {}
        @Override public void addError(Status status, Throwable ex, int i) {}
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(Status status, int i) {}
        @Override public void addWarn(Status status, int i) {}
        @Override public void addError(Status status, int i) {}
        @Override public void add(Status status, Throwable ex, int i, String s) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s) {}
        @Override public void addError(Status status, Throwable ex, int i, String s) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void addInfo(Status status, int i, String s) {}
        @Override public void addWarn(Status status, int i, String s) {}
        @Override public void addError(Status status, int i, String s) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2) {}
        @Override public void add(Status status, int i, String s, String s2) {}
        @Override public void addInfo(Status status, int i, String s, String s2) {}
        @Override public void addWarn(Status status, int i, String s, String s2) {}
        @Override public void addError(Status status, int i, String s, String s2) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, String s2, String s3) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addInfo(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addWarn(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addError(Status status, Throwable ex, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addInfo(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addWarn(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addError(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
    }

    @Test
    public void testSetLayout() {
        // ----- arrange -------------------------------------------------------
        // a minimal concrete OutputStreamAppender
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<DeferredProcessingAware>() {
            @Override
            public OutputStream getOutputStream() {
                // make the method public to match the superclass signature
                return new ByteArrayOutputStream();
            }
        };

        // set up a context with a TestStatusManager to capture warnings
        ContextBase context = new ContextBase();
        TestStatusManager statusManager = new TestStatusManager();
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
