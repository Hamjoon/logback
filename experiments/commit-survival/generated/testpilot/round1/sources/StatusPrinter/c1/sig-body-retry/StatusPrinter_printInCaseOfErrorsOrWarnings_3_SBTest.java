package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#printInCaseOfErrorsOrWarnings(Context, long)}.
 * The test covers:
 * <ul>
 *   <li>Null {@code Context} argument → {@link IllegalArgumentException}</li>
 *   <li>Context with a {@code null} {@code StatusManager} → warning message printed</li>
 *   <li>Context with a warning status above the threshold → the warning is printed</li>
 *   <li>Context with only an info status below the threshold → nothing is printed</li>
 * </ul>
 */
public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBTest {

    /**
     * A {@link Context} implementation that deliberately returns {@code null}
     * for {@link Context#getStatusManager()}. This is used to verify the
     * behaviour of {@link StatusPrinter#printInCaseOfErrorsOrWarnings}
     * when the context lacks a status manager.
     */
    private static class NoStatusManagerContext extends ContextBase {
        @Override
        public ch.qos.logback.core.status.StatusManager getStatusManager() {
            return null; // deliberately break the contract for testing
        }
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // -----------------------------------------------------------------
        // 1. Null context should throw IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(null, 0L);
            fail("Expected IllegalArgumentException for null context");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // -----------------------------------------------------------------
        // Capture System.out (StatusPrinter writes to System.out)
        // -----------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // 2. Context with a null StatusManager → prints a specific warning
            // -----------------------------------------------------------------
            Context ctxNoSM = new NoStatusManagerContext();
            ctxNoSM.setName("NoSM");

            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxNoSM, 0L);
            String outNoSM = baos.toString();
            assertThat(outNoSM, Matchers.containsString(
                    "WARN: Context named \"NoSM\" has no status manager"));
            baos.reset();

            // -----------------------------------------------------------------
            // 3. Context with a warning status above the threshold → prints it
            // -----------------------------------------------------------------
            ContextBase ctxWarn = new ContextBase();
            ctxWarn.setName("WithWarn");
            // ContextBase creates a BasicStatusManager by default
            ctxWarn.getStatusManager().add(
                    new WarnStatus("a warning for testing", new Object()));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWarn, 0L);
            String outWarn = baos.toString();
            assertThat(outWarn, Matchers.containsString("WARN"));
            assertThat(outWarn, Matchers.containsString("a warning for testing"));
            baos.reset();

            // -----------------------------------------------------------------
            // 4. Context with only an INFO status below the threshold → no output
            // -----------------------------------------------------------------
            ContextBase ctxInfo = new ContextBase();
            ctxInfo.setName("InfoOnly");
            ctxInfo.getStatusManager().add(
                    new InfoStatus("just an info", new Object()));
            // Use a future threshold so the existing status (timestamped now) is ignored
            long futureThreshold = System.currentTimeMillis() + 10_000L;
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxInfo, futureThreshold);
            String outInfo = baos.toString();
            assertEquals("Expected no output when no warnings/errors are present", "", outInfo.trim());

        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
