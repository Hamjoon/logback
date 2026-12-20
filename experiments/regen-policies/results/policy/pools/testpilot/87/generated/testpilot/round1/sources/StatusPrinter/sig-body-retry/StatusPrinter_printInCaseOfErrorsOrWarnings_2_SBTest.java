package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBTest {

    /**
     * Minimal concrete {@link Status} implementation used only for the purpose of this test.
     * The real {@code StatusImpl} class is not available in the class‑path of the kata,
     * therefore we provide a simple subclass that forwards the constructor arguments to
     * the protected {@code Status} constructor.
     */
    private static class SimpleStatus extends Status {
        SimpleStatus(Object origin, String message, int level) {
            super(origin, message, level);
        }
    }

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- set‑up mocks -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ----- create a status with level ERROR -----------------------------
        Status errorStatus = new SimpleStatus(this, "critical error occurred", Status.ERROR);

        // ----- create a status with level WARN (optional) --------------------
        Status warnStatus = new SimpleStatus(this, "something looks odd", Status.WARN);

        // ----- first scenario: list contains an error -----------------------
        List<Status> errorList = Arrays.asList(errorStatus, warnStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(errorList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // invoke the method under test
        StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext);

        // restore original System.out
        System.setOut(originalOut);

        String printed = outContent.toString();

        // ----- assertions for the error case --------------------------------
        assertThat("Output should contain the error message", printed,
                containsString("critical error occurred"));
        assertThat("Output should contain the warning message", printed,
                containsString("something looks odd"));
        assertThat("Output should contain the header line", printed,
                containsString("WARNINGS AND ERRORS"));

        // ----- second scenario: list contains only INFO (no error/warn) ------
        Status infoStatus = new SimpleStatus(this, "all is fine", Status.INFO);
        Mockito.when(mockStatusManager.getCopyOfStatusList())
                .thenReturn(Collections.singletonList(infoStatus));

        // capture again
        outContent.reset();
        System.setOut(new PrintStream(outContent));

        // invoke again
        StatusPrinter.printInCaseOfErrorsOrWarnings(mockContext);

        // restore
        System.setOut(originalOut);

        printed = outContent.toString();

        // ----- assertions for the no‑error case ----------------------------
        assertThat("When there are no errors or warnings nothing should be printed",
                printed, isEmptyOrNullString());
    }
}
