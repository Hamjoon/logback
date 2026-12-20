package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#closeOutputStream()}.
 */
public class OutputStreamAppender_closeOutputStream_6_SDTest {

    /**
     * Concrete subclass exposing the protected {@code closeOutputStream()} method.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        // No encoder needed for this test; we just expose the protected method.
        public void invokeClose() {
            super.closeOutputStream();
        }

        @Override
        public void start() {
            // No‑op – we never start the appender in this test.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        @Override
        public void setEncoder(Encoder<Object> encoder) {
            // No‑op – encoder is irrelevant for closeOutputStream().
        }
    }

    @Test
    public void testCloseOutputStream() throws Exception {
        // ---------- Setup ----------
        // Create the appender and give it a Context so that a StatusManager is available.
        TestAppender appender = new TestAppender();
        appender.setContext(new ContextBase());

        // ---------- Normal successful close ----------
        OutputStream normalOut = Mockito.mock(OutputStream.class);

        // inject the mock OutputStream into the protected field
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(appender, normalOut);

        // invoke the method under test
        appender.invokeClose();

        // verify that close() was called exactly once
        Mockito.verify(normalOut, Mockito.times(1)).close();

        // the field should be cleared (null) after closing
        assertNull("outputStream should be null after close", outField.get(appender));

        // ---------- Close that throws IOException ----------
        OutputStream failingOut = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(failingOut).close();

        // reset the field to the failing mock
        outField.set(appender, failingOut);

        // clear any previous status entries
        appender.getStatusManager().clear();

        // invoke again – this time an exception is expected internally
        appender.invokeClose();

        // verify that close() was still attempted
        Mockito.verify(failingOut, Mockito.times(1)).close();

        // the status manager should contain an ErrorStatus with a relevant message
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertThat("At least one ErrorStatus should be present",
                statuses, hasItem(instanceOf(ErrorStatus.class)));

        boolean messageMatches = statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Failed to close"));
        assertTrue("ErrorStatus message should mention failure to close", messageMatches);
    }
}
