package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StatusPrinter#print(StatusManager)}.
 */
public class StatusPrinter_print_7_STest {

    @Test
    public void testPrint() {
        // --- arrange ---------------------------------------------------------
        // Create a mock Status that returns a known message and level.
        Status mockStatus = Mockito.mock(Status.class);
        String expectedMessage = "test status message";
        Mockito.when(mockStatus.getMessage()).thenReturn(expectedMessage);
        // Use INFO level (0) – any level works for the purpose of this test.
        Mockito.when(mockStatus.getLevel()).thenReturn(Status.INFO);
        // No throwable, no origin – keep it simple.
        Mockito.when(mockStatus.getThrowableProxy()).thenReturn(null);
        Mockito.when(mockStatus.getOrigin()).thenReturn(null);
        // Timestamp is printed, but we don't need to assert on it.
        Mockito.when(mockStatus.getTimeStamp()).thenReturn(System.currentTimeMillis());

        // Mock the StatusManager to return a list containing the mock status.
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        List<Status> statusList = Collections.singletonList(mockStatus);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // --- act -----------------------------------------------------------
            StatusPrinter.print(mockManager);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // --- assert -----------------------------------------------------------
        String output = baos.toString();

        // The printed output should contain the message we set.
        assertThat(output, Matchers.containsString(expectedMessage));

        // It should also contain the textual representation of the level (INFO).
        assertThat(output, Matchers.containsString("INFO"));
    }
}
