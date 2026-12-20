package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.core.net.server.ServerSocketAppender;

/**
 * Tests for {@link AbstractServerSocketAppender#getServerSocketFactory()}.
 */
public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Use the concrete ServerSocketAppender provided by Logback.
        ServerSocketAppender<Object> appender = new ServerSocketAppender<>();

        // 1. When no custom factory is set, the default factory should be returned.
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        ServerSocketFactory returnedDefault = appender.getServerSocketFactory();
        assertSame(
                "Expected the default ServerSocketFactory when none is configured",
                defaultFactory,
                returnedDefault
        );

        // 2. After setting a custom factory, the same instance should be returned.
        ServerSocketFactory customFactory = Mockito.mock(ServerSocketFactory.class);
        appender.setServerSocketFactory(customFactory);
        ServerSocketFactory returnedCustom = appender.getServerSocketFactory();
        assertSame(
                "Expected the custom ServerSocketFactory after it has been set",
                customFactory,
                returnedCustom
        );
    }
}
