package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link StatusPrinter#print(Context, long)}.
 */
public class StatusPrinter_print_6_SBDTest {

    @Test
    public void testPrintWhenStatusManagerIsNullWritesWarning() {
        // Arrange: mock a Context that returns a name and a null StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getName()).thenReturn("testContext");
        Mockito.when(mockContext.getStatusManager()).thenReturn(null);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Act: invoke the method under test
            StatusPrinter.print(mockContext, 0L);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Assert: the warning message is printed
        String output = capturedOut.toString();
        assertThat(output, containsString(
                "WARN: Context named \"testContext\" has no status manager"));
    }
}
