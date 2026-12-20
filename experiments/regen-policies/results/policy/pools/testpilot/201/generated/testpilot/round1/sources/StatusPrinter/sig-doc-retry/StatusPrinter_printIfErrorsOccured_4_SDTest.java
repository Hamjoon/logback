package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

public class StatusPrinter_printIfErrorsOccured_4_SDTest {

    @Test
    public void testPrintIfErrorsOccured() {
        // Capture System.out so we can inspect what StatusPrinter prints.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // ------------------------------------------------------------
            // Set‑up common mocks
            // ------------------------------------------------------------
            Context context = Mockito.mock(Context.class);
            StatusManager statusManager = Mockito.mock(StatusManager.class);
            when(context.getStatusManager()).thenReturn(statusManager);

            // ------------------------------------------------------------
            // 1) No error statuses – nothing should be printed
            // ------------------------------------------------------------
            List<Status> infoOnly = new ArrayList<>();
            infoOnly.add(new InfoStatus("just an info message", null));
            when(statusManager.getCopyOfStatusList()).thenReturn(infoOnly);

            StatusPrinter.printIfErrorsOccured(context);
            String outputWithoutError = captured.toString();
            assertThat(outputWithoutError, isEmptyString());

            // Reset the capture buffer for the next scenario
            captured.reset();

            // ------------------------------------------------------------
            // 2) At least one error status – the printer should output something
            // ------------------------------------------------------------
            List<Status> mixed = new ArrayList<>();
            mixed.add(new InfoStatus("info before error", null));
            mixed.add(new ErrorStatus("critical error happened", null));
            when(statusManager.getCopyOfStatusList()).thenReturn(mixed);

            StatusPrinter.printIfErrorsOccured(context);
            String outputWithError = captured.toString();
            assertThat(outputWithError, containsString("critical error happened"));
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
