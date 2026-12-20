package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class StatusPrinterTest {

    /**
     * A thin test double that records every call made to {@link StatusPrinter2}.
     * It does **not** perform any real printing – it only stores the arguments
     * it receives so that the static delegating methods in {@link StatusPrinter}
     * can be verified.
     */
    private static class RecordingStatusPrinter2 extends StatusPrinter2 {
        PrintStream lastPrintStream;
        Object printInCaseOfErrorsOrWarningsContext;
        long printInCaseOfErrorsOrWarningsThreshold;
        Object printIfErrorsOccuredContext;
        Object printContext;
        long printContextThreshold;
        Object printStatusManager;
        long printStatusManagerThreshold;
        List<Status> printedStatusList;
        StringBuilder buildSb;
        String buildIndent;
        Status buildStatus;

        @Override
        public void setPrintStream(PrintStream printStream) {
            this.lastPrintStream = printStream;
        }

        @Override
        public void printInCaseOfErrorsOrWarnings(Context context) {
            this.printInCaseOfErrorsOrWarningsContext = context;
            this.printInCaseOfErrorsOrWarningsThreshold = 0L;
        }

        @Override
        public void printInCaseOfErrorsOrWarnings(Context context, long threshold) {
            this.printInCaseOfErrorsOrWarningsContext = context;
            this.printInCaseOfErrorsOrWarningsThreshold = threshold;
        }

        @Override
        public void printIfErrorsOccured(Context context) {
            this.printIfErrorsOccuredContext = context;
        }

        @Override
        public void print(Context context) {
            this.printContext = context;
            this.printContextThreshold = 0L;
        }

        @Override
        public void print(Context context, long threshold) {
            this.printContext = context;
            this.printContextThreshold = threshold;
        }

        @Override
        public void print(StatusManager sm) {
            this.printStatusManager = sm;
            this.printStatusManagerThreshold = 0L;
        }

        @Override
        public void print(StatusManager sm, long threshold) {
            this.printStatusManager = sm;
            this.printStatusManagerThreshold = threshold;
        }

        @Override
        public void print(List<Status> statusList) {
            this.printedStatusList = statusList;
        }

        @Override
        public void buildStr(StringBuilder sb, String indentation, Status s) {
            this.buildSb = sb;
            this.buildIndent = indentation;
            this.buildStatus = s;
        }
    }

    /**
     * Replace the private static final {@code SINGLETON} field inside
     * {@link StatusPrinter} with a test double.
     */
    private static RecordingStatusPrinter2 injectRecordingSingleton() throws Exception {
        RecordingStatusPrinter2 recorder = new RecordingStatusPrinter2();

        Field singletonField = StatusPrinter.class.getDeclaredField("SINGLETON");
        singletonField.setAccessible(true);

        // Remove the final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(singletonField, singletonField.getModifiers() & ~Modifier.FINAL);

        // Inject our recorder
        singletonField.set(null, recorder);
        return recorder;
    }

    @Test
    public void testSetPrintStreamDelegates() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        StatusPrinter.setPrintStream(ps);

        assertSame("PrintStream should be delegated to StatusPrinter2", ps, recorder.lastPrintStream);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_NoThreshold() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        // Pass null context – we only care about delegation
        StatusPrinter.printInCaseOfErrorsOrWarnings(null);

        assertNull("Context argument should be null", recorder.printInCaseOfErrorsOrWarningsContext);
        assertEquals("Threshold should default to 0", 0L, recorder.printInCaseOfErrorsOrWarningsThreshold);
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings_WithThreshold() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        Context dummyContext = null; // using null again for simplicity
        long threshold = 12345L;
        StatusPrinter.printInCaseOfErrorsOrWarnings(dummyContext, threshold);

        assertSame("Context should be passed through", dummyContext, recorder.printInCaseOfErrorsOrWarningsContext);
        assertEquals("Threshold should be passed through", threshold, recorder.printInCaseOfErrorsOrWarningsThreshold);
    }

    @Test
    public void testPrintIfErrorsOccured() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        Context dummyContext = null;
        StatusPrinter.printIfErrorsOccured(dummyContext);

        assertSame("Context should be passed to printIfErrorsOccured", dummyContext, recorder.printIfErrorsOccuredContext);
    }

    @Test
    public void testPrint_Context_NoThreshold() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        Context dummyContext = null;
        StatusPrinter.print(dummyContext);

        assertSame("Context should be passed to print()", dummyContext, recorder.printContext);
        assertEquals("Threshold should default to 0", 0L, recorder.printContextThreshold);
    }

    @Test
    public void testPrint_Context_WithThreshold() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        Context dummyContext = null;
        long threshold = 999L;
        StatusPrinter.print(dummyContext, threshold);

        assertSame("Context should be passed to print(context,threshold)", dummyContext, recorder.printContext);
        assertEquals("Threshold should be passed to print(context,threshold)", threshold, recorder.printContextThreshold);
    }

    @Test
    public void testPrint_StatusManager_NoThreshold() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        StatusManager sm = null;
        StatusPrinter.print(sm);

        assertSame("StatusManager should be passed to print(StatusManager)", sm, recorder.printStatusManager);
        assertEquals("Threshold should default to 0", 0L, recorder.printStatusManagerThreshold);
    }

    @Test
    public void testPrint_StatusManager_WithThreshold() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        StatusManager sm = null;
        long threshold = 42L;
        StatusPrinter.print(sm, threshold);

        assertSame("StatusManager should be passed to print(StatusManager,threshold)", sm, recorder.printStatusManager);
        assertEquals("Threshold should be passed correctly", threshold, recorder.printStatusManagerThreshold);
    }

    @Test
    public void testPrint_StatusList() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        List<Status> list = Collections.emptyList();
        StatusPrinter.print(list);

        assertSame("Status list should be forwarded", list, recorder.printedStatusList);
    }

    @Test
    public void testBuildStrDelegates() throws Exception {
        RecordingStatusPrinter2 recorder = injectRecordingSingleton();

        StringBuilder sb = new StringBuilder();
        String indentation = "  ";
        Status status = null; // null is acceptable for delegation test
        StatusPrinter.buildStr(sb, indentation, status);

        assertSame("StringBuilder should be passed to buildStr", sb, recorder.buildSb);
        assertEquals("Indentation should be passed to buildStr", indentation, recorder.buildIndent);
        assertSame("Status should be passed to buildStr", status, recorder.buildStatus);
    }
}
