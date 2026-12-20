package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_printInCaseOfErrorsOrWarnings_2_SBDTest {

    @Test
    public void testPrintInCaseOfErrorsOrWarnings() {
        // --------------------------------------------------------------------
        // Arrange – mock a Context and its StatusManager
        // --------------------------------------------------------------------
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // --------------------------------------------------------------------
        // Scenario 1 – only INFO status → nothing should be printed
        // --------------------------------------------------------------------
        Status info = new InfoStatus("just info", null);
        Mockito.when(statusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(info));

        ByteArrayOutputStream outInfo = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outInfo));
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        } finally {
            System.setOut(originalOut);
        }
        assertThat(outInfo.toString(), is(emptyString()));

        // --------------------------------------------------------------------
        // Scenario 2 – WARN and ERROR present → output must contain them
        // --------------------------------------------------------------------
        Status warn = new WarnStatus("something warned", null);
        Status error = new ErrorStatus("something failed", null);
        List<Status> mixed = Arrays.asList(info, warn, error);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(mixed);

        ByteArrayOutputStream outMixed = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outMixed));
        try {
            StatusPrinter.printInCaseOfErrorsOrWarnings(context);
        } finally {
            System.setOut(originalOut);
        }
        String output = outMixed.toString();

        // The printed lines contain the level name and the message we supplied
        assertThat(output, containsString("WARN"));
        assertThat(output, containsString("ERROR"));
        assertThat(output, containsString("something warned"));
        assertThat(output, containsString("something failed"));
    }
}
