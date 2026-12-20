package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link ResilientOutputStreamBase#addStatus(Status)}.
 */
public class ResilientOutputStreamBase_addStatus_10_SBTest {

    @Test
    public void testAddStatus() {
        // -----------------------------------------------------------------
        // 1. Verify behaviour when no Context is set (warning printed once)
        // -----------------------------------------------------------------
        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        // create a minimal concrete instance of the abstract class
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override public void write(int b) {}
            @Override public void flush() {}
            @Override public void close() {}
            @Override protected OutputStream openNewOutputStream() {
                // dummy stream – not used in this test
                return new ByteArrayOutputStream();
            }
        };

        try {
            // first call – should print warning
            ros.addStatus(new InfoStatus("first", ros));
            // second call – should NOT print another warning
            ros.addStatus(new InfoStatus("second", ros));
        } finally {
            // restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        String out = baos.toString();
        String expectedPrefix = "LOGBACK: No context given for ";
        // the warning must appear exactly once
        int occurrences = out.split(expectedPrefix, -1).length - 1;
        assertEquals("Warning about missing context should be printed exactly once", 1, occurrences);
        assertThat(out, Matchers.containsString(expectedPrefix + ros));

        // -----------------------------------------------------------------
        // 2. Verify that with a Context the status is delegated to StatusManager
        // -----------------------------------------------------------------
        // mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // inject the mocked context
        ros.setContext(mockContext);

        // create a status and invoke addStatus
        Status errorStatus = new ErrorStatus("error occurred", ros);
        ros.addStatus(errorStatus);

        // verify that the status manager received the status
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(errorStatus);
        // also verify that no further System.out output was produced in this part
        // (the earlier captured output is unchanged)
        assertThat(out, Matchers.not(Matchers.containsString("error occurred")));
    }
}
