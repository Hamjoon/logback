package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    // Minimal concrete implementation of the abstract class.
    // We extend ServerSocketAppender (which already implements the
    // abstract members of AbstractServerSocketAppender) and only need
    // to provide the append method.
    private static class DummyAppender extends ServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op – we are only interested in the server‑socket‑factory logic
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        DummyAppender appender = new DummyAppender();

        // 1. When no factory is set, the default factory should be returned
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        ServerSocketFactory obtainedDefault = appender.getServerSocketFactory();
        assertSame(
                "Should return the default ServerSocketFactory when none is configured",
                defaultFactory,
                obtainedDefault
        );

        // 2. When a custom factory is supplied, it should be returned
        ServerSocketFactory customFactory = Mockito.mock(ServerSocketFactory.class);
        appender.setServerSocketFactory(customFactory);
        ServerSocketFactory obtainedCustom = appender.getServerSocketFactory();
        assertSame(
                "Should return the custom ServerSocketFactory that was set",
                customFactory,
                obtainedCustom
        );
    }
}
