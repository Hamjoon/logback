package ch.qos.logback.core.util;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class StatusPrinter_print_7_SBTest {

    @Test
    public void testPrint() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8.name()));

        try {
            // Create a minimal StatusManager implementation that stores statuses in a list
            StatusManager sm = new StatusManager() {
                private final List<Status> statusList = new ArrayList<>();

                @Override
                public void add(Status status) {
                    statusList.add(status);
                }

                @Override
                public void add(Status status, int i) {
                    // not needed for this test
                    add(status);
                }

                @Override
                public List<Status> getCopyOfStatusList() {
                    return new ArrayList<>(statusList);
                }

                @Override
                public void clear() {
                    statusList.clear();
                }

                @Override
                public void addInfo(String msg) {
                    add(new InfoStatus(msg, this));
                }

                @Override
                public void addInfo(String msg, Throwable ex) {
                    add(new InfoStatus(msg, this, ex));
                }

                @Override
                public void addWarn(String msg) {
                    // not needed for this test
                }

                @Override
                public void addWarn(String msg, Throwable ex) {
                    // not needed for this test
                }

                @Override
                public void addError(String msg) {
                    // not needed for this test
                }

                @Override
                public void addError(String msg, Throwable ex) {
                    // not needed for this test
                }
            };

            // Add a known status
            sm.add(new InfoStatus("JUnit test status message", this));

            // Invoke the method under test
            StatusPrinter.print(sm);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Verify that the printed output contains the message we added
        String output = captured.toString(StandardCharsets.UTF_8.name());
        assertThat(output, containsString("JUnit test status message"));
    }
}
