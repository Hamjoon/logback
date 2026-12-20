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

public class StatusPrinter_print_6_STest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create a few concrete Status objects with different levels
        Status errorStatus = new ErrorStatus("error occurred", this);
        Status warnStatus  = new WarnStatus("warning issued", this);
        Status infoStatus  = new InfoStatus("just info", this);

        List<Status> allStatuses = Arrays.asList(errorStatus, warnStatus, infoStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(allStatuses);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            // threshold = WARN => should print ERROR and WARN, but not INFO
            StatusPrinter.print(mockContext, Status.WARN);

            // ----- assert ------------------------------------------------------
            String output = baos.toString();

            // the toString of Status includes the level name and the message
            assertTrue("Output should contain error message", output.contains("error occurred"));
            assertTrue("Output should contain warning message", output.contains("warning issued"));
            assertFalse("Output should NOT contain info message", output.contains("just info"));
        } finally {
            // restore original System.out even if the test fails
            System.setOut(originalOut);
        }
    }
}
