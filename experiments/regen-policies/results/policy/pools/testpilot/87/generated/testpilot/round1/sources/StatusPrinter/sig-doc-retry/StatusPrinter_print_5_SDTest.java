package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;

public class StatusPrinter_print_5_SDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create a mock Status with a known message and level
        Status mockStatus = mock(Status.class);
        when(mockStatus.getLevel()).thenReturn(Status.INFO);
        when(mockStatus.getMessage()).thenReturn("sample status message");
        // In newer Logback versions the method is getThrowable(), not getThrowableProxy()
        when(mockStatus.getThrowable()).thenReturn(null);
        when(mockStatus.getOrigin()).thenReturn(null);

        // make the StatusManager return a list containing the mock Status
        List<Status> statusList = new ArrayList<>();
        statusList.add(mockStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(mockContext);
        } finally {
            // ----- cleanup -----------------------------------------------------
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String printed = baos.toString();

        // the printed output should contain the message we set on the mock status
        assertThat(printed, containsString("sample status message"));
        // it should also contain the textual representation of the level (INFO)
        assertThat(printed, containsString("INFO"));

        // verify that the printer actually queried the status manager
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).getCopyOfStatusList();
    }
}
