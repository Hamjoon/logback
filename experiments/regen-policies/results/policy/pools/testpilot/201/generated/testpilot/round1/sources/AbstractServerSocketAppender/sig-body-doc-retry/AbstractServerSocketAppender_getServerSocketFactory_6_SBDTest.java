package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.ServerSocketAppender;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Method;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link AbstractServerSocketAppender#getServerSocketFactory()}.
 */
public class AbstractServerSocketAppender_getServerSocketFactory_6_SBDTest {

    /**
     * Verifies that the default implementation returns {@link ServerSocketFactory#getDefault()}
     * and that a subclass can override the method to return a custom factory.
     */
    @Test
    public void testGetServerSocketFactory() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify the default implementation
        // --------------------------------------------------------------------
        TestAppender defaultAppender = new TestAppender();

        Method getFactoryMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("getServerSocketFactory");
        getFactoryMethod.setAccessible(true);

        ServerSocketFactory defaultFactory = (ServerSocketFactory) getFactoryMethod.invoke(defaultAppender);
        assertSame("The default implementation should return ServerSocketFactory.getDefault()",
                ServerSocketFactory.getDefault(), defaultFactory);

        // --------------------------------------------------------------------
        // 2. Verify that a subclass can override the method
        // --------------------------------------------------------------------
        ServerSocketFactory customFactory = Mockito.mock(ServerSocketFactory.class);
        OverriddenAppender overriddenAppender = new OverriddenAppender(customFactory);

        ServerSocketFactory returnedFactory = (ServerSocketFactory) getFactoryMethod.invoke(overriddenAppender);
        assertSame("Overridden implementation should return the custom factory supplied",
                customFactory, returnedFactory);
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that provides a no‑op {@code append} method.
     *
     * <p>We extend {@link ServerSocketAppender} (a concrete subclass of
     * {@link AbstractServerSocketAppender}) so that all abstract members of the
     * base class are already implemented. This avoids having to provide stub
     * implementations for methods such as {@code getPST()} that are required
     * by {@code AbstractServerSocketAppender}.</p>
     */
    private static class TestAppender extends ServerSocketAppender {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    /**
     * Subclass that overrides {@code getServerSocketFactory()} to return a
     * user‑supplied factory.
     */
    private static class OverriddenAppender extends TestAppender {
        private final ServerSocketFactory factory;

        OverriddenAppender(ServerSocketFactory factory) {
            this.factory = factory;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return factory;
        }
    }
}
