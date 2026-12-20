package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_append_5_STest {

    // concrete appender that records a successful write
    static class RecordingAppender extends AbstractServerSocketAppender<String> {
        boolean writeCalled = false;
        String writtenEvent = null;

        @Override
        protected void write(String event) throws IOException {
            writeCalled = true;
            writtenEvent = event;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // not needed for this test
            return null;
        }

        // AbstractServerSocketAppender also declares an abstract getPST() method.
        // For the purpose of this test we can simply return null.
        @Override
        protected ServerSocket getPST() {
            return null;
        }

        // expose the protected append method for the test
        public void publicAppend(String event) {
            super.append(event);
        }
    }

    // concrete appender that always throws an IOException on write
    static class ThrowingAppender extends AbstractServerSocketAppender<String> {
        @Override
        protected void write(String event) throws IOException {
            throw new IOException("simulated failure");
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return null;
        }

        @Override
        protected ServerSocket getPST() {
            return null;
        }

        public void publicAppend(String event) {
            super.append(event);
        }
    }

    @Test
    public void testAppend() {
        // -------------------------------------------------
        // 1. Normal flow – write should be invoked only after start()
        // -------------------------------------------------
        RecordingAppender app = new RecordingAppender();

        // appender is not started yet – write must NOT be called
        app.publicAppend("first");
        assertFalse("write must not be called before start()", app.writeCalled);
        assertNull(app.writtenEvent);

        // start the appender and invoke append again
        app.start();
        app.publicAppend("second");
        assertTrue("write must be called after start()", app.writeCalled);
        assertEquals("second", app.writtenEvent);

        // -------------------------------------------------
        // 2. Error flow – write throws, addError must be invoked
        // -------------------------------------------------
        ThrowingAppender throwing = new ThrowingAppender();
        // spy to verify protected addError call
        ThrowingAppender spy = Mockito.spy(throwing);
        spy.start();

        // invoke append – it will trigger an exception inside write()
        spy.publicAppend("boom");

        // verify that addError was called with the expected message and exception type
        Mockito.verify(spy).addError(
                Mockito.eq("Failed to write event"),
                Mockito.any(IOException.class)
        );
    }
}
