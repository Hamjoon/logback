package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import javax.net.ServerSocketFactory;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_getPort_Test {

    /**
     * The mock appender used in all test cases.
     */
    private AbstractServerSocketAppender<String> appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for the tests. All abstract methods are implemented with harmless
     * defaults because the tests only exercise {@code getPort}/{@code setPort}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // These two methods are not declared in the current version of
        // AbstractServerSocketAppender, so we do not annotate them with @Override.
        protected PreSerializationTransformer<String> getPST() {
            return null;
        }

        protected void postProcessEvent(String eventObject) {
            // no‑op
        }

//         @Override
//         protected ServerListener createServerListener(ServerRunner serverRunner) {
//             return null;
//         }

//         @Override
//         protected ServerRunner createServerRunner(ServerListener serverListener, AppenderBase<String> appender) {
//             return null;
//         }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return null;
        }

        @Override
        protected java.net.InetAddress getInetAddress() throws java.net.UnknownHostException {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Use a real instance so that the constructor runs and the default port is set.
        appender = new TestAppender();
    }

    @Test
    void defaultPortShouldBeAbstractSocketAppenderDefaultPort() {
        // The field `port` is initialised with AbstractSocketAppender.DEFAULT_PORT.
        int expected = AbstractSocketAppender.DEFAULT_PORT;
        assertEquals(expected, appender.getPort(), "The default port should match AbstractSocketAppender.DEFAULT_PORT");
    }

    @Test
    void setPortShouldUpdateReturnedValue() {
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort(), "After calling setPort, getPort should return the newly set value");
    }

    @Test
    void setPortWithZeroAndNegativeValues() {
        // Zero is a legal value for a ServerSocket (let the OS pick a free port)
        appender.setPort(0);
        assertEquals(0, appender.getPort(), "Port should be set to 0");
        // Negative ports are not valid for a real socket, but the setter does not validate.
        // The test ensures the setter simply stores the value.
        int negativePort = -1;
        appender.setPort(negativePort);
        assertEquals(negativePort, appender.getPort(), "Port should be set to the negative value supplied");
    }

    @Test
    void setPortWithMaximumIntegerValue() {
        // Integer.MAX_VALUE should be stored unchanged.
        int maxInt = Integer.MAX_VALUE;
        appender.setPort(maxInt);
        assertEquals(maxInt, appender.getPort(), "Port should be set to Integer.MAX_VALUE without alteration");
    }

    @Test
    void multipleSetPortCalls_LastCallWins() {
        // First call.
        appender.setPort(1000);
        assertEquals(1000, appender.getPort(), "After first setPort(1000) call, getPort should return 1000");
        // Second call overrides the first.
        appender.setPort(2000);
        assertEquals(2000, appender.getPort(), "After second setPort(2000) call, getPort should return 2000");
    }
}