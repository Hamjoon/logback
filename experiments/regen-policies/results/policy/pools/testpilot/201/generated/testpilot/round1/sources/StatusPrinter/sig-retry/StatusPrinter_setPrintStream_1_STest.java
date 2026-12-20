package ch.qos.logback.core.util;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StatusPrinter#setPrintStream(java.io.PrintStream)}.
 */
public class StatusPrinter_setPrintStream_1_STest {

    /**
     * Minimal {@link StatusManager} implementation used only for this test.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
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
        public void add(StatusListener listener) {
            // no‑op for this simple implementation
        }

        @Override
        public void remove(StatusListener listener) {
            // no‑op for this simple implementation
        }

        @Override
        public void addInfo(String msg) {
            add(new InfoStatus(msg, null));
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            add(new InfoStatus(msg, null, ex));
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

        @Override
        public boolean isErrorFree() {
            return statusList.stream().noneMatch(s -> s.getLevel() == Status.ERROR);
        }

        @Override
        public boolean isWarnOrHigher() {
            return statusList.stream().anyMatch(s -> s.getLevel() >= Status.WARN);
        }

        @Override
        public void addListener(StatusListener listener) {
            // deprecated alias – no‑op
        }

        @Override
        public void removeListener(StatusListener listener) {
            // deprecated alias – no‑op
        }
    }

    @Test
    public void testSetPrintStream() throws Exception {
        // Prepare a custom PrintStream that writes into a byte array.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream customPrintStream = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        // Remember the original stream so we can restore it after the test.
        PrintStream originalPrintStream = System.out;

        // Switch the static PrintStream used by StatusPrinter.
        StatusPrinter.setPrintStream(customPrintStream);
        try {
            // Build a simple StatusManager with a single status entry.
            SimpleStatusManager statusManager = new SimpleStatusManager();
            statusManager.add(new InfoStatus("test-message-123", null));

            // Invoke the printer – it should write to our custom stream.
            StatusPrinter.print(statusManager);

            // Verify that the output contains the expected message.
            String output = baos.toString(StandardCharsets.UTF_8.name());
            assertThat(output, Matchers.containsString("test-message-123"));
        } finally {
            // Restore the original PrintStream to avoid side‑effects for other tests.
            StatusPrinter.setPrintStream(originalPrintStream);
        }
    }
}
