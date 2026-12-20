package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SDTest {

    /**
     * Concrete subclass that exposes the protected members of {@link AbstractSocketAppender}
     * and records calls to {@code addError}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private String lastErrorMessage;
        private Throwable lastErrorThrowable;

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public void start() {
            // invoke the protected start logic of AppenderBase
            super.start();
        }

        @Override
        protected void startInternal() {
            // no‑op – we only need the appender to be in the “started” state
        }

        @Override
        protected void stopInternal() {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // capture the error for assertions instead of delegating to the real StatusManager
            this.lastErrorMessage = msg;
            this.lastErrorThrowable = ex;
        }

        // -----------------------------------------------------------------
        // The abstract method required by AbstractSocketAppender
        // -----------------------------------------------------------------
        @Override
        protected PatternLayoutBase<Object> getPST() {
            // not needed for this test – return null
            return null;
        }

        // helpers to retrieve the captured error information
        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        public Throwable getLastErrorThrowable() {
            return lastErrorThrowable;
        }
    }

    @Test
    public void testConnectionFailed() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete appender and configure it
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(1234);
        // use a tiny reconnection delay so that a new connector is created
        // but we do not actually wait for it – the thread will start immediately
        appender.setReconnectionDelay(Duration.buildByMilliseconds(1));
        appender.start();                     // puts the appender into the “started” state

        // -----------------------------------------------------------------
        // Mock the inner (private) SocketConnector class
        // -----------------------------------------------------------------
        Class<?> connectorClass = Class.forName(
                "ch.qos.logback.core.net.AbstractSocketAppender$SocketConnector");
        Object mockConnector = Mockito.mock(connectorClass);

        // inject the mock into the appender (the field is private)
        Field connectorField = AbstractSocketAppender.class.getDeclaredField("connector");
        connectorField.setAccessible(true);
        connectorField.set(appender, mockConnector);

        RuntimeException failure = new RuntimeException("simulated failure");

        // -----------------------------------------------------------------
        // Act – invoke the method under test via reflection (the type is private)
        // -----------------------------------------------------------------
        Method connectionFailedMethod = AbstractSocketAppender.class.getDeclaredMethod(
                "connectionFailed", connectorClass, Throwable.class);
        connectionFailedMethod.setAccessible(true);
        connectionFailedMethod.invoke(appender, mockConnector, failure);

        // -----------------------------------------------------------------
        // Assert – verify that an error was recorded with the expected message
        // -----------------------------------------------------------------
        String expectedMessage = "Failed to connect to localhost:1234";
        assertEquals("The error message recorded by addError() is incorrect",
                expectedMessage, appender.getLastErrorMessage());
        assertSame("The throwable recorded by addError() is not the one passed in",
                failure, appender.getLastErrorThrowable());

        // -----------------------------------------------------------------
        // Assert – verify that the original connector was replaced
        // -----------------------------------------------------------------
        Object currentConnector = connectorField.get(appender);
        assertNotNull("A new connector should have been created after failure", currentConnector);
        assertNotSame("The connector reference should have been replaced", mockConnector, currentConnector);
    }
}
