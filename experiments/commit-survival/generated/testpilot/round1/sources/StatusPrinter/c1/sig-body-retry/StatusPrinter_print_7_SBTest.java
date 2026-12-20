package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusPrinter#print(StatusManager)}.
 */
public class StatusPrinter_print_7_SBTest {

    /**
     * A very small {@link StatusManager} implementation that stores statuses in memory.
     * It implements only the methods required for the test; all other methods are no‑ops.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();
        private Context context;
        private int level = 0; // default level (INFO)

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void add(Status status, int i) {
            // ignore the integer argument – not needed for this test
            add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return Collections.unmodifiableList(new ArrayList<>(statusList));
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public void setLevel(int level) {
            this.level = level;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public void addListener(StatusListener listener) {
            // no listeners needed for the test
        }

        @Override
        public void removeListener(StatusListener listener) {
            // no listeners needed for the test
        }

        @Override
        public void addInfo(String msg) {
            add(new ch.qos.logback.core.status.InfoStatus(msg, this));
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            add(new ch.qos.logback.core.status.InfoStatus(msg, this, ex));
        }

        @Override
        public void addInfo(String msg, Object... args) {
            add(new ch.qos.logback.core.status.InfoStatus(msg, this));
        }

        @Override
        public void addWarn(String msg) {
            add(new ch.qos.logback.core.status.WarnStatus(msg, this));
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            add(new ch.qos.logback.core.status.WarnStatus(msg, this, ex));
        }

        @Override
        public void addWarn(String msg, Object... args) {
            add(new ch.qos.logback.core.status.WarnStatus(msg, this));
        }

        @Override
        public void addError(String msg) {
            add(new ch.qos.logback.core.status.ErrorStatus(msg, this));
        }

        @Override
        public void addError(String msg, Throwable ex) {
            add(new ch.qos.logback.core.status.ErrorStatus(msg, this, ex));
        }

        @Override
        public void addError(String msg, Object... args) {
            add(new ch.qos.logback.core.status.ErrorStatus(msg, this));
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }
    }

    @Test
    public void testPrint() {
        // Arrange – create a context and a status manager with a single error status
        Context context = new ContextBase();
        context.setName("testContext");

        SimpleStatusManager sm = new SimpleStatusManager();
        sm.setContext(context);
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
