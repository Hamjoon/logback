package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.OutputStream;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * invoke the {@code connectionFailed} method and inspect the resulting status.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender() {
            // give the appender a context so that a StatusManager is created
            setContext(new ContextBase());
            setName("TEST");
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – we never actually log anything in this test
        }

        @Override
        public void start() {
            // invoke the super implementation to initialise the appender correctly
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        /**
         * {@link AbstractSocketAppender} declares this method as abstract.
         * For the purpose of this test we do not need a real {@link OutputStream},
         * so we simply return {@code null}.
         */
        @Override
        protected OutputStream getPST() {
            return null;
        }
    }

    @Test
    public void testConnectionFailed() {
        // arrange – create the appender and a dummy connector / exception
        TestSocketAppender appender = new TestSocketAppender();
        appender.start();

        // ensure the status list is empty before the failure
        List<Status> before = appender.getStatusManager().getCopyOfStatusList();
        assertTrue("pre‑condition: no status entries", before.isEmpty());

        SocketConnector dummyConnector = null; // the method does not dereference it in our test
        RuntimeException failure = new RuntimeException("simulated connection failure");

        // act – invoke the method under test
        appender.connectionFailed(dummyConnector, failure);

        // assert – exactly one error status should have been added and it must contain the exception
        List<Status> after = appender.getStatusManager().getCopyOfStatusList();
        assertEquals("one status entry should be added", 1, after.size());

        Status status = after.get(0);
        assertTrue("the status must be an ErrorStatus", status instanceof ErrorStatus);
        assertSame("the throwable stored in the status must be the original exception",
                failure, status.getThrowable());
    }
}
