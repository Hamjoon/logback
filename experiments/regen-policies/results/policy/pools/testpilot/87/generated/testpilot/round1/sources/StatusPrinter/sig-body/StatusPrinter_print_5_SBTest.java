package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Test for {@link StatusPrinter#print(Context)}.
 *
 * The test creates a mock {@link Context} whose {@link StatusManager}
 * returns a list containing an {@link InfoStatus}, a {@link WarnStatus}
 * and an {@link ErrorStatus}. The output printed to {@code System.out}
 * is captured and verified to contain the expected level strings and
 * messages.
 */
public class StatusPrinter_print_5_SBTest {

    @Test
    public void testPrint() {
        // -----------------------------------------------------------------
        // Arrange: mock Context and StatusManager, prepare a list of statuses
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        List<Status> statusList = new ArrayList<>();
        // use the test class itself as the origin object – any non‑null object works
        statusList.add(new InfoStatus("info message", this));
        statusList.add(new WarnStatus("warn message", this));
        statusList.add(new ErrorStatus("error message", this));

        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ---------------------------------------------------------------
        // Capture System.out
        // ---------------------------------------------------------------
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // -----------------------------------------------------------
            // Act: invoke the method under test
            // -----------------------------------------------------------
            StatusPrinter.print(mockContext);
        } finally {
            // -----------------------------------------------------------
            // Restore original System.out even if the test fails
            // -----------------------------------------------------------
            System.setOut(originalOut);
        }

        // ---------------------------------------------------------------
        // Assert: the printed output contains the expected fragments
        // ---------------------------------------------------------------
        String output = capturedOut.toString();

        // each status line starts with the level name followed by the message
        assertThat(output, Matchers.containsString("INFO"));
        assertThat(output, Matchers.containsString("info message"));
        assertThat(output, Matchers.containsString("WARN"));
        assertThat(output, Matchers.containsString("warn message"));
        assertThat(output, Matchers.containsString("ERROR"));
        assertThat(output, Matchers.containsString("error message"));
    }
}
