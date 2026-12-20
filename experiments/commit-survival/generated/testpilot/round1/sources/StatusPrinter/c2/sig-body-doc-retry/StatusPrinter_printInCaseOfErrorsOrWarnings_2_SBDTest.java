package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        try {
            // ---------- 1. Context with only INFO status (nothing should be printed) ----------
            ContextBase ctxInfo = new ContextBase();
            ctxInfo.getStatusManager().add(new InfoStatus("info only", this));

            ByteArrayOutputStream outInfo = new ByteArrayOutputStream();
            System.setErr(new PrintStream(outInfo));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxInfo);
            String resultInfo = outInfo.toString().trim();
            assertTrue("No output expected when only INFO statuses are present", resultInfo.isEmpty());

            // ---------- 2. Context with a WARN status (output should contain the warning) ----------
            ContextBase ctxWarn = new ContextBase();
            ctxWarn.getStatusManager().add(new WarnStatus("a warning", this));

            ByteArrayOutputStream outWarn = new ByteArrayOutputStream();
            System.setErr(new PrintStream(outWarn));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWarn);
            String resultWarn = outWarn.toString();
            assertTrue("Output should contain the word WARN", resultWarn.contains("WARN"));
            assertTrue("Output should contain the warning message", resultWarn.contains("a warning"));

            // ---------- 3. Context with an ERROR status and an exception (output should contain error and stack trace) ----------
            ContextBase ctxError = new ContextBase();
            RuntimeException ex = new RuntimeException("boom");
            ctxError.getStatusManager().add(new ErrorStatus("an error", this, ex));

            ByteArrayOutputStream outError = new ByteArrayOutputStream();
            System.setErr(new PrintStream(outError));
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxError);
            String resultError = outError.toString();
            assertTrue("Output should contain the word ERROR", resultError.contains("ERROR"));
            assertTrue("Output should contain the error message", resultError.contains("an error"));
            assertTrue("Output should contain the exception type", resultError.contains("RuntimeException"));
            assertTrue("Output should contain the exception message", resultError.contains("boom"));
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
}
