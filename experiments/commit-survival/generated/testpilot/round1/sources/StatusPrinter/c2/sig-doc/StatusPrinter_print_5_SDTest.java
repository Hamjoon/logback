package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link StatusPrinter#print(Context)}.
 */
public class StatusPrinter_print_5_SDTest {

    @Test
    public void testPrint() {
        // ----- arrange -------------------------------------------------------
        // mock a Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);

        // create a status that carries a throwable
        RuntimeException exception = new RuntimeException("boom");
        ErrorStatus errorStatus = new ErrorStatus("test error", null, exception);
        List<Status> statusList = Collections.singletonList(errorStatus);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            // ----- act ---------------------------------------------------------
            StatusPrinter.print(context);
        } finally {
            // restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString();

        // the first line must be the string built by StatusUtil
        String expectedFirstLine = StatusUtil.buildStrFromStatus(errorStatus);
        assertThat(output, Matchers.containsString(expectedFirstLine));

        // each line of the throwable's stack trace must appear in the output
        String[] throwableLines = ThrowableToStringArray.convert(exception);
        for (String line : throwableLines) {
            assertThat(output, Matchers.containsString(line));
        }
    }
}
