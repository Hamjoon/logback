package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusPrinter#print(StatusManager)}.
 */
public class StatusPrinter_print_7_STest {

    @Test
    public void testPrint() {
        // --- arrange ---------------------------------------------------------
        // create a couple of Status objects
        Status infoStatus = new InfoStatus("info-message", null);
        ErrorStatus errorStatus = new ErrorStatus("error-message", null, new RuntimeException("boom"));

        // mock a StatusManager that returns the above statuses
        @SuppressWarnings("unchecked")
        StatusManager sm = Mockito.mock(StatusManager.class);
        List<Status> statusList = new ArrayList<>();
        statusList.add(infoStatus);
        statusList.add(errorStatus);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // --- act -----------------------------------------------------------
            StatusPrinter.print(sm);
        } finally {
            // restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // --- assert -----------------------------------------------------------
        String output = baos.toString();

        // the messages we added must appear in the printed output
        assertThat(output, containsString("info-message"));
        assertThat(output, containsString("error-message"));

        // the stack trace of the RuntimeException must be printed as well
        assertThat(output, containsString("java.lang.RuntimeException"));
        assertThat(output, containsString("boom"));
    }
}
