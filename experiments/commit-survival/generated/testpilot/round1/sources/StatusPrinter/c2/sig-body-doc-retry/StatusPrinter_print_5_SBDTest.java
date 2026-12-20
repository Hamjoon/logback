package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class StatusPrinter_print_5_SBDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // the name is not used by StatusPrinter (it prints the context's toString()),
        // but we keep it for completeness
        Mockito.when(mockContext.getName()).thenReturn("testContext");

        // create a single error status that will be returned by the manager
        ErrorStatus errorStatus = new ErrorStatus("test error message", mockContext,
                new RuntimeException("boom"));
        List<Status> statusList = Collections.singletonList(errorStatus);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(mockContext);
        } finally {
            // ----- cleanup ----------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = capturedOut.toString();

        // the mock's toString() is printed, not the name; ensure the output contains the mock identifier
        assertThat(output, containsString("Mock for Context"));
        // the error message should appear
        assertThat(output, containsString("test error message"));
        // the stack trace of the throwable should be printed (at least the exception class name)
        assertThat(output, containsString("java.lang.RuntimeException: boom"));
    }
}
