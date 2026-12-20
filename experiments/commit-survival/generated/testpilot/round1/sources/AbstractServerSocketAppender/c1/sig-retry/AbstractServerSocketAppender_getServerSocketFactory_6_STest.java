package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    /**
     * The original test tried to create a concrete subclass of
     * {@link AbstractServerSocketAppender}.  In the version of Logback used in the
     * kata the abstract class contains an additional abstract method
     * {@code getPST()}, which makes the subclass incomplete and therefore does
     * not compile.  Moreover the {@code setServerSocketFactory} method is
     * {@code protected}, so it cannot be called from the test.
     *
     * <p>To avoid dealing with those implementation details we create a Mockito
     * mock of the abstract class that delegates to the real (non‑abstract) methods
     * (using {@code CALLS_REAL_METHODS}).  The mock does not need to implement any
     * abstract methods because they are never invoked by the test.  The custom
     * {@link ServerSocketFactory} is injected via reflection, which works
     * regardless of the visibility of the setter.</p>
     */
    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create a mock that calls real methods for the concrete parts of the class.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(
                        AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // 1. When no custom factory is set, the default factory should be returned.
        ServerSocketFactory defaultFactory = appender.getServerSocketFactory();
        assertNotNull("Default ServerSocketFactory must not be null", defaultFactory);
        assertEquals("Should return the JVM default ServerSocketFactory",
                ServerSocketFactory.getDefault(), defaultFactory);

        // 2. After setting a custom factory, the same instance must be returned.
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);

        // The setter is protected, so we set the field directly via reflection.
        Field factoryField = AbstractServerSocketAppender.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        factoryField.set(appender, mockFactory);

        ServerSocketFactory returnedFactory = appender.getServerSocketFactory();
        assertSame("Custom ServerSocketFactory should be returned after being set",
                mockFactory, returnedFactory);
    }
}
