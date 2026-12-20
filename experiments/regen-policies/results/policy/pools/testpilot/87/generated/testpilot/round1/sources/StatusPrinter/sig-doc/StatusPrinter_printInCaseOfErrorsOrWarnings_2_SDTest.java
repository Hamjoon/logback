package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.SimpleStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ----- set up mocks -------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // ----- capture System.out --------------------------------------------
        PrintStream originalOut = System.out;
        try {
            // 1) No warnings or errors -> nothing should be printed
            List<Status> emptyStatusList = Collections.emptyList();
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(emptyStatusList);

            ByteArrayOutputStream out1 = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out1));
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
            System.out.flush();

            assertEquals("Expected no output when there are no WARN/ERROR statuses",
                    "", out1.toString().trim());

            // 2) At least one warning -> the whole status list should be printed
            SimpleStatus warning = new SimpleStatus(Status.WARN, "test warning message");
            List<Status> warningList = Arrays.asList(warning);
            Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(warningList);

            ByteArrayOutputStream out2 = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out2));
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
            System.out.flush();

            String printed = out2.toString();
            assertThat("Expected the warning message to be printed",
                    printed, containsString("test warning message"));
        } finally {
            // restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
