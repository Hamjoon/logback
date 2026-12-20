package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class StatusPrinter_print_6_SDTest {

    @Test
    public void testPrint() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context context = Mockito.mock(Context.class);
        StatusManager statusManager = Mockito.mock(StatusManager.class);
        Mockito.when(context.getStatusManager()).thenReturn(statusManager);
        // also stub the generic getObject call used internally (defensive)
        Mockito.when(context.getObject(CoreConstants.STATUS_MANAGER)).thenReturn(statusManager);

        // create three status objects with distinct timestamps
        Status low = new ErrorStatus("low‑msg", this);
        low.setTimestamp(1_000L);                     // below threshold

        Status high = new ErrorStatus("high‑msg", this);
        high.setTimestamp(5_000L);                    // above threshold

        RuntimeException ex = new RuntimeException("boom");
        Status errorWithException = new ErrorStatus("exception‑msg", this, ex);
        errorWithException.setTimestamp(6_000L);      // above threshold

        List<Status> statusList = Arrays.asList(low, high, errorWithException);
        Mockito.when(statusManager.getCopyOfStatusList()).thenReturn(statusList);

        // capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, "UTF-8"));

        // ----- act -----------------------------------------------------------
        long threshold = 2_000L; // only statuses with timestamp > 2000 should be printed
        StatusPrinter.print(context, threshold);

        // ----- restore -------------------------------------------------------
        System.setOut(originalOut);
        String output = baos.toString("UTF-8");

        // ----- assert --------------------------------------------------------
        // messages with timestamps above the threshold must appear
        assertThat(output, containsString("high‑msg"));
        assertThat(output, containsString("exception‑msg"));
        // the low‑timestamp message must NOT appear
        assertThat(output, not(containsString("low‑msg")));
        // the stack trace of the exception must be printed (at least the first line)
        assertThat(output, containsString("java.lang.RuntimeException: boom"));
    }
}
