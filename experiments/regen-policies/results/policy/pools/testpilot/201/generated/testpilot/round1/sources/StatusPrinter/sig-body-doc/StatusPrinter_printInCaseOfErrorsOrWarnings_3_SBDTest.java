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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_3_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // ---------- scenario 1 : a warning after the threshold -> output must be produced ----------
        long threshold = 1000L;

        // mock a Status that is a WARN and occurs after the threshold
        Status warningStatus = Mockito.mock(Status.class);
        Mockito.when(warningStatus.getLevel()).thenReturn(Status.WARN);
        Mockito.when(warningStatus.getTimestamp()).thenReturn(threshold + 10L);

        // mock the StatusManager to return the above status
        StatusManager smWithWarning = Mockito.mock(StatusManager.class);
        List<Status> warningList = Collections.singletonList(warningStatus);
        Mockito.when(smWithWarning.getCopyOfStatusList()).thenReturn(warningList);

        // mock a Context that returns the above StatusManager
        Context ctxWithWarning = Mockito.mock(Context.class);
        Mockito.when(ctxWithWarning.getStatusManager()).thenReturn(smWithWarning);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWithWarning, threshold);
        } finally {
            System.setOut(originalOut);
        }

        String printed1 = outContent.toString();
        assertThat("When a warning after the threshold exists, output should not be empty",
                printed1, not(isEmptyOrNullString()));

        // ---------- scenario 2 : only an INFO before the threshold -> no output ----------
        Status infoStatus = Mockito.mock(Status.class);
        Mockito.when(infoStatus.getLevel()).thenReturn(Status.INFO);
        Mockito.when(infoStatus.getTimestamp()).thenReturn(threshold - 10L);

        StatusManager smWithoutWarning = Mockito.mock(StatusManager.class);
        List<Status> infoList = Collections.singletonList(infoStatus);
        Mockito.when(smWithoutWarning.getCopyOfStatusList()).thenReturn(infoList);

        Context ctxWithoutWarning = Mockito.mock(Context.class);
        Mockito.when(ctxWithoutWarning.getStatusManager()).thenReturn(smWithoutWarning);

        // capture System.out again
        ByteArrayOutputStream outContent2 = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent2));

        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(ctxWithoutWarning, threshold);
        } finally {
            System.setOut(originalOut);
        }

        String printed2 = outContent2.toString();
        assertThat("When no warning/error after the threshold exists, output should be empty",
                printed2, anyOf(isEmptyOrNullString(), equalTo("")));
    }
}
