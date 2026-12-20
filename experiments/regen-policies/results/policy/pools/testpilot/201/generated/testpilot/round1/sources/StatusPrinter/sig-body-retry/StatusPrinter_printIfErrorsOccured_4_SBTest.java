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

public class StatusPrinter_printIfErrorsOccured_4_SBTest {

    @Test
    public void testPrintIfErrorsOccured() throws Exception {
        // Arrange – mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockManager);

        // Create a single error status (concrete implementation of Status)
        Status errorStatus = new ErrorStatus("test error message", null);
        List<Status> statusList = Collections.singletonList(errorStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.err output (StatusPrinter prints to System.err)
        PrintStream originalErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setErr(new PrintStream(captured, true, "UTF-8"));

        try {
            // Act – invoke the method under test
            StatusPrinter.printIfErrorsOccured(mockContext);
        } finally {
            // Restore original System.err
            System.setErr(originalErr);
        }

        // Assert – the error message should have been printed
        String output = captured.toString("UTF-8");
        assertThat(output, containsString("test error message"));
        // The printed line usually contains the level name "ERROR"
        assertThat(output, containsString("ERROR"));
    }
}
