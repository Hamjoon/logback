package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class StatusPrinter_print_6_SBDTest {

    @Test
    public void testPrint() {
        // Preserve original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -------------------------------------------------
            // 1. Verify IllegalArgumentException for null context
            // -------------------------------------------------
            try {
                // Cast null to Context to disambiguate the overloaded print methods
                StatusPrinter.print((Context) null, 0L);
                fail("Expected IllegalArgumentException when context is null");
            } catch (IllegalArgumentException e) {
                assertEquals("Context argument cannot be null", e.getMessage());
            }

            // -------------------------------------------------
            // 2. Verify warning message when context has no StatusManager
            // -------------------------------------------------
            Context mockContext = Mockito.mock(Context.class);
            Mockito.when(mockContext.getName()).thenReturn("myTestContext");
            Mockito.when(mockContext.getStatusManager()).thenReturn(null);

            // invoke the method under test
            StatusPrinter.print(mockContext, 0L);

            // capture and verify output
            String output = baos.toString();
            assertTrue("Output should contain warning about missing StatusManager",
                    output.contains("WARN: Context named \"myTestContext\" has no status manager"));
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
