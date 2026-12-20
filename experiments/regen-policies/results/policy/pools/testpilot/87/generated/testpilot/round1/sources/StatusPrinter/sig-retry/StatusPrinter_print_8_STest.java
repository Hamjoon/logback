package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class StatusPrinter_print_8_STest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // create three Status objects with different levels
        Status infoStatus = new InfoStatus("info message", this);
        Status warnStatus = new WarnStatus("warn message", this);
        Status errorStatus = new ErrorStatus("error message", this);

        // mock a StatusManager that returns the above list
        StatusManager sm = mock(StatusManager.class);
        List<Status> allStatuses = Arrays.asList(infoStatus, warnStatus, errorStatus);
        when(sm.getCopyOfStatusList()).thenReturn(allStatuses);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // threshold set to WARN, so INFO should be filtered out
            StatusPrinter.print(sm, Status.WARN);

            // ----- assert ------------------------------------------------------
            String output = baos.toString("UTF-8");

            // INFO must NOT appear
            assertThat(output, not(containsString("info message")));

            // WARN and ERROR must appear
            assertThat(output, containsString("WARN"));
            assertThat(output, containsString("warn message"));
            assertThat(output, containsString("ERROR"));
            assertThat(output, containsString("error message"));

            // The order should be the same as the list (WARN before ERROR)
            int warnIdx = output.indexOf("warn message");
            int errorIdx = output.indexOf("error message");
            assertTrue("WARN should be printed before ERROR", warnIdx != -1 && errorIdx != -1 && warnIdx < errorIdx);
        } catch (Exception e) {
            fail("Exception during test execution: " + e);
        } finally {
            // restore original System.out
            System.setOut(originalOut);
        }
    }
}
