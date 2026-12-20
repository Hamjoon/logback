package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_SBTest {

    /**
     * A minimal concrete subclass that records every {@link Status} passed to {@code addStatus}
     * and provides a dummy {@code openNewOutputStream} implementation.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        final List<Status> recorded = new ArrayList<>();

        TestResilientOutputStreamBase() {
            // Use Logback's ready‑made Context implementation.
            setContext(new ContextBase());
        }

        @Override
        protected void addStatus(Status status) {
            recorded.add(status);
        }

        @Override
        public String getDescription() {
            return "test-output-stream";
        }

        @Override
        protected OutputStream openNewOutputStream() {
            // The actual stream is irrelevant for this test – we just need a non‑null value.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();

        // Call the method 6 times – the limit in Logback is 5.
        for (int i = 1; i <= 6; i++) {
            ros.addStatusIfCountNotOverLimit(new ErrorStatus("error " + i, ros));
        }

        // After 5 calls we should have 6 recorded statuses:
        // 5 ErrorStatus + 1 InfoStatus (the suppression notice).
        assertEquals("Unexpected number of recorded statuses after 6 invocations", 6, ros.recorded.size());

        // Verify the first five are the ErrorStatus instances we supplied.
        for (int i = 0; i < 5; i++) {
            Status s = ros.recorded.get(i);
            assertTrue("Expected an ErrorStatus at index " + i, s instanceof ErrorStatus);
            assertEquals("error " + (i + 1), s.getMessage());
        }

        // The sixth status must be the suppression InfoStatus.
        Status suppression = ros.recorded.get(5);
        assertTrue("Expected an InfoStatus as the suppression message", suppression instanceof InfoStatus);
        assertTrue("Suppression message should contain the description",
                suppression.getMessage().contains("Will supress future messages regarding test-output-stream"));
    }
}
