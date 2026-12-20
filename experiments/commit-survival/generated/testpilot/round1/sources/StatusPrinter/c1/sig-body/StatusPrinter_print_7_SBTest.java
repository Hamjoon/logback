package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#print(StatusManager)}.
 */
public class StatusPrinter_print_7_SBTest {

    @Test
    public void testPrint() {
        // Arrange – create a context and a status manager with a single error status
        Context context = new ContextBase();
        context.setName("testContext");

        StatusManager sm = new BasicStatusManager();
        sm.add(new ErrorStatus("test error", this, new RuntimeException("boom")));

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8.name()));
        try {
            // Act – invoke the method under test
            StatusPrinter.print(sm);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Assert – the printed output contains the expected information
        String output = baos.toString(StandardCharsets.UTF_8);
        assertThat(output, Matchers.containsString("testContext"));
        assertThat(output, Matchers.containsString("test error"));
        assertThat(output, Matchers.containsString("java.lang.RuntimeException: boom"));
    }
}
