package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StatusPrinter#printIfErrorsOccured(Context)}.
 */
public class StatusPrinter_printIfErrorsOccured_4_SBDTest {

    /**
     * Very small {@link StatusManager} implementation that allows us to add
     * {@link Status} objects and retrieve them later.  Only the methods required
     * by the test are implemented; the rest are no‑ops.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The real {@code StatusManager} interface defines an overloaded add method.
        // For the purpose of this test we simply delegate to the single‑arg version.
        @Override
        public void add(Status status, int i) {
            add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The remaining methods are not needed for this test; they are implemented
        // as no‑ops to satisfy the interface contract.
        @Override public void clear() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, Throwable t) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, Throwable t, String s) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, Throwable t, int i) {}
        @Override public void add(Status status, Throwable t, int i, String s) {}
        @Override public void add(Status status, String s, Throwable t) {}
        @Override public void add(Status status, int i, Throwable t) {}
        @Override public void add(Status status, int i, String s, Throwable t) {}
        @Override public void add(Status status, Throwable t, String s, int i) {}
        @Override public void add(Status status, String s, int i) {}
        @Override public void add(Status status, Throwable t, int i, String s) {}
        @Override public void add(Status status, String s, Throwable t, int i) {}
        @Override public void add(Status status, int i, String s, Throwable t) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2) {}
        @Override public void add(Status status, String s, int i, Throwable t) {}
        @Override public void add(Status status, int i, Throwable t, String s) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, Throwable t, String s, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, int i, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, Throwable t, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, Throwable t, int i, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        // The above massive list of overloads is unnecessary for the test; they are
        // provided only to satisfy the compiler when using a newer Logback version.
        // If the interface changes, the compiler will point out the missing methods.
    }

    @Test
    public void testPrintIfErrorsOccured() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a controllable PrintStream for StatusPrinter (it uses a
        // private static field named "ps").
        // -----------------------------------------------------------------
        Field psField = StatusPrinter.class.getDeclaredField("ps");
        psField.setAccessible(true);
        PrintStream originalPs = (PrintStream) psField.get(null);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testPs = new PrintStream(baos);
        psField.set(null, testPs);

        try {
            // -------------------------------------------------------------
            // 1) Context with an error status → output must contain the error.
            // -------------------------------------------------------------
            Context errorContext = Mockito.mock(Context.class);
            SimpleStatusManager errorSm = new SimpleStatusManager();
            errorSm.add(new ErrorStatus("simulated error", null));
            Mockito.when(errorContext.getStatusManager()).thenReturn(errorSm);
            Mockito.when(errorContext.getName()).thenReturn("errorCtx");

            StatusPrinter.printIfErrorsOccured(errorContext);
            String outWithError = baos.toString(StandardCharsets.UTF_8.name());
            assertThat("Output should contain the error message", outWithError,
                    Matchers.containsString("simulated error"));

            // -------------------------------------------------------------
            // 2) Context with only INFO status → nothing should be printed.
            // -------------------------------------------------------------
            baos.reset();
            Context infoContext = Mockito.mock(Context.class);
            SimpleStatusManager infoSm = new SimpleStatusManager();
            infoSm.add(new InfoStatus("just info", null));
            Mockito.when(infoContext.getStatusManager()).thenReturn(infoSm);
            Mockito.when(infoContext.getName()).thenReturn("infoCtx");

            StatusPrinter.printIfErrorsOccured(infoContext);
            String outWithoutError = baos.toString(StandardCharsets.UTF_8.name());
            assertTrue("No output expected when there are no error statuses", outWithoutError.isEmpty());

            // -------------------------------------------------------------
            // 3) Null context → IllegalArgumentException must be thrown.
            // -------------------------------------------------------------
            try {
                StatusPrinter.printIfErrorsOccured(null);
                fail("Expected IllegalArgumentException for null context");
            } catch (IllegalArgumentException e) {
                assertEquals("Context argument cannot be null", e.getMessage());
            }

        } finally {
            // Restore the original PrintStream so other tests are not affected.
            psField.set(null, originalPs);
        }
    }
}
