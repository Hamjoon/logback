package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getPort_Test {

    /**
     * Mocked transformer required by the abstract base class.
     */
    @Mock
    private PreSerializationTransformer<String> mockPst;

    /**
     * Instance under test.
     */
    private TestAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        TestAppender(PreSerializationTransformer<String> pst) {
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }
        // Overriding start/stop is *not* required for the current tests because the
        // base implementation does not depend on a remote host being configured.
        // Keeping the original behaviour ensures we are testing the real lifecycle.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new TestAppender(mockPst);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was invoked in future tests.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    @DisplayName("Default port should be AbstractSocketAppender.DEFAULT_PORT")
    void defaultPortIsCorrect() {
        // given – the appender is freshly constructed (handled in @BeforeEach)
        // when
        int actualPort = appender.getPort();
        // then
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, actualPort, "The default port should match the constant DEFAULT_PORT");
    }

    @Test
    @DisplayName("setPort updates the value returned by getPort")
    void setPortUpdatesPort() {
        // given
        int newPort = 12345;
        // when
        appender.setPort(newPort);
        int actualPort = appender.getPort();
        // then
        assertEquals(newPort, actualPort, "After calling setPort, getPort should return the newly set value");
    }

    @Test
    @DisplayName("setPort(-1) stores the unconventional negative value")
    void setPortNegativeValue() {
        // given
        int unconventional = -1;
        // when
        appender.setPort(unconventional);
        int actualPort = appender.getPort();
        // then
        assertEquals(unconventional, actualPort, "Getter should reflect the exact value set, even if it is negative");
    }

    @Test
    @DisplayName("setPort(0) stores zero")
    void setPortZeroValue() {
        // given
        int zero = 0;
        // when
        appender.setPort(zero);
        int actualPort = appender.getPort();
        // then
        assertEquals(zero, actualPort, "Zero is a valid integer for the setter; getter must return 0");
    }

    @Test
    @DisplayName("setPort(Integer.MAX_VALUE) stores the maximum int value")
    void setPortMaxIntValue() {
        // given
        int max = Integer.MAX_VALUE;
        // when
        appender.setPort(max);
        int actualPort = appender.getPort();
        // then
        assertEquals(max, actualPort, "Getter should return Integer.MAX_VALUE when it is set");
    }

    @Test
    @DisplayName("setPort(Integer.MIN_VALUE) stores the minimum int value")
    void setPortMinIntValue() {
        // given
        int min = Integer.MIN_VALUE;
        // when
        appender.setPort(min);
        int actualPort = appender.getPort();
        // then
        assertEquals(min, actualPort, "Getter should return Integer.MIN_VALUE when it is set");
    }

    @Test
    @DisplayName("Explicitly setting the default constant does not change behaviour")
    void setPortExplicitDefault() {
        // given
        int defaultPort = AbstractSocketAppender.DEFAULT_PORT;
        // when
        appender.setPort(defaultPort);
        int actualPort = appender.getPort();
        // then
        assertEquals(defaultPort, actualPort, "Setting the port to the default constant should still return that constant");
    }

    @Test
    @DisplayName("Multiple setPort calls – last call wins")
    void setPortMultipleCalls() {
        // given
        int first = 1111;
        int second = 2222;
        // when
        appender.setPort(first);
        appender.setPort(second);
        int actualPort = appender.getPort();
        // then
        assertEquals(second, actualPort, "The most recent setPort invocation should overwrite previous values");
    }

    @Test
    @DisplayName("Calling start() does not modify the default port")
    void startDoesNotAlterPort() {
        // given – appender is freshly constructed; default port expected
        // when
        // lifecycle start – should be a no‑op regarding port
        appender.start();
        int actualPort = appender.getPort();
        // then
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, actualPort, "Lifecycle start must not change the stored port value");
    }

    @Test
    @DisplayName("Calling stop() does not modify the default port")
    void stopDoesNotAlterPort() {
        // given – appender is freshly constructed; default port expected
        // when
        // lifecycle stop – should be a no‑op regarding port
        appender.stop();
        int actualPort = appender.getPort();
        // then
        assertEquals(AbstractSocketAppender.DEFAULT_PORT, actualPort, "Lifecycle stop must not change the stored port value");
    }
}