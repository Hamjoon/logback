package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_print_8_SBTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // Mock three Status objects with different levels
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getMessage()).thenReturn("info message");

        Status warnStatus = Mockito.mock(Status.class);
        Mockito.when(warnStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warnStatus.getMessage()).thenReturn("warn message");

        Status errorStatus = Mockito.mock(Status.class);
        Mockito.when(errorStatus.getLevel()).thenReturn(Status.ERROR);
        Mockito.when(errorStatus.getMessage()).thenReturn("error message");

        // The manager returns the list in the order we define
        List<Status> statusList = Arrays.asList(infoStatus, warnStatus, errorStatus);
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.err (StatusPrinter writes to System.err)
        PrintStream originalErr = System.err;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setErr(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // Threshold set to WARN – INFO should be filtered out
            StatusPrinter.print(sm, Status.WARN);
        } finally {
            // ----- cleanup ------------------------------------------------------
            System.setErr(originalErr);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // The output must contain the messages for WARN and ERROR
        assertThat(output, containsString("warn message"));
        assertThat(output, containsString("error message"));

        // The INFO message must NOT appear
        assertThat(output, not(containsString("info message")));

        // Additionally, ensure that the level strings appear (optional but useful)
        assertThat(output, anyOf(containsString("WARN"), containsString("WARN -")));
        assertThat(output, anyOf(containsString("ERROR"), containsString("ERROR -")));
    }
}
