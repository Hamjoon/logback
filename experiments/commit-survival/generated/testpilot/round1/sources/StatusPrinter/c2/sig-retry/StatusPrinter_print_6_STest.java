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
import java.util.Collections;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

public class StatusPrinter_print_6_STest {

    @Test
    public void testPrint() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockContext.getName()).thenReturn("testContext");
        // NOTE: CoreConstants.VERSION_KEY does not exist in the current Logback version,
        // so we simply omit setting a version on the context.

        // create a single error status that should be printed
        ErrorStatus errorStatus = new ErrorStatus("boom! something went wrong", this);
        // make the manager return this status in its copy‑of‑list method
        Mockito.when(mockStatusManager.getCopyOfStatusList())
               .thenReturn(Collections.singletonList(errorStatus));

        // capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos, true, "UTF-8"));

        try {
            // ----- act ---------------------------------------------------------
            // threshold set to ERROR so the created status will be printed
            StatusPrinter.print(mockContext, Status.ERROR);
        } finally {
            // restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // ----- assert --------------------------------------------------------
        String output = baos.toString("UTF-8");

        // basic header information
        assertThat(output, containsString("testContext"));
        // version is not set, so we do not assert its presence

        // the status we injected
        assertThat(output, containsString("ERROR"));
        assertThat(output, containsString("boom! something went wrong"));
    }
}
