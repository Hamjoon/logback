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
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class StatusPrinter_print_5_SBTest {

    @Test
    public void testPrint() throws Exception {
        // Arrange – mock Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // Create a couple of Status objects, one normal and one with an exception
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("Info message", context));
        statusList.add(new ErrorStatus("Error message", context, new RuntimeException("boom")));

        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, "UTF-8"));

        try {
            // Act – invoke the method under test
            StatusPrinter.print(context);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert – verify that the printed output contains the expected information
        String output = baos.toString("UTF-8");
        assertThat(output, containsString("Info message"));
        assertThat(output, containsString("Error message"));
        // The stack trace of the RuntimeException should be printed
        assertThat(output, containsString("java.lang.RuntimeException: boom"));
    }
}
