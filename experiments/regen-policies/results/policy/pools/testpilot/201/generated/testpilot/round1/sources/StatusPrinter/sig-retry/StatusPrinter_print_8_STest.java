package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StatusPrinter_print_8_STest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // a minimal Context required by Status objects
        Context ctx = new ContextBase();

        // two statuses with different levels
        Status infoStatus = new InfoStatus("info message", null);
        infoStatus.setContext(ctx);
        Status errorStatus = new ErrorStatus("error message", null);
        errorStatus.setContext(ctx);

        // mock a StatusManager that returns the two statuses
        StatusManager sm = Mockito.mock(StatusManager.class);
        Mockito.when(sm.getCopyOfStatusList()).thenReturn(Arrays.asList(infoStatus, errorStatus));

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // low threshold: everything should be printed
            StatusPrinter.print(sm, Status.INFO);
            String lowThresholdOutput = baos.toString();

            // ----- assert ------------------------------------------------------
            assertThat(lowThresholdOutput, containsString("info message"));
            assertThat(lowThresholdOutput, containsString("error message"));

            // reset the capture buffer
            baos.reset();

            // high threshold: only ERROR (or higher) should be printed
            StatusPrinter.print(sm, Status.ERROR);
            String highThresholdOutput = baos.toString();

            assertThat(highThresholdOutput, not(containsString("info message")));
            assertThat(highThresholdOutput, containsString("error message"));
        } finally {
            // ----- cleanup ------------------------------------------------------
            System.setOut(originalOut);
        }
    }
}
