package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    // Minimal concrete implementation of the abstract class
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        DummyAppender appender = new DummyAppender();

        // 1. When no factory is set, the default factory should be returned
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        ServerSocketFactory obtainedDefault = appender.getServerSocketFactory();
        assertSame("Should return the default ServerSocketFactory when none is configured",
                defaultFactory, obtainedDefault);

        // 2. When a custom factory is supplied, it should be returned
        ServerSocketFactory customFactory = Mockito.mock(ServerSocketFactory.class);
        appender.setServerSocketFactory(customFactory);
        ServerSocketFactory obtainedCustom = appender.getServerSocketFactory();
        assertSame("Should return the custom ServerSocketFactory that was set",
                customFactory, obtainedCustom);
    }
}
