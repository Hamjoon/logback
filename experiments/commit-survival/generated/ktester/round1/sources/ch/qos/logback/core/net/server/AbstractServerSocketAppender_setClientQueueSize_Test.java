package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.net.ServerSocket;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setClientQueueSize_Test {

    @Mock
    PreSerializationTransformer<String> // injected by Mockito
    mockPst;

    private TestableServerSocketAppender<String> appender;

    /**
     * Minimal concrete implementation required to instantiate the abstract class.
     *
     * @param <E> the type AbstractServerSocketAppender_setClientQueueSize_Testthe logging event
     */
    private static class TestableServerSocketAppender<E> extends AbstractServerSocketAppender<E> {

        // The PST mock is injected by the test class.
        private final PreSerializationTransformer<E> pst;

        TestableServerSocketAppender(PreSerializationTransformer<E> pst) {
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(E event) {
            // no‑op for this test
        }

        // The following abstract methods are not needed for the
        // setClientQueueSize test, but must be present to satisfy the compiler.
        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test.
        appender = new TestableServerSocketAppender<>(mockPst);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> typicalPositiveValues() {
        return Stream.of(// small positive value
        Arguments.of(10), // default constant value
        Arguments.of(100), // large positive value
        Arguments.of(1000));
    }

    private static Stream<Arguments> boundaryAndSpecialValues() {
        return Stream.of(// zero is allowed
        Arguments.of(0), // negative value
        Arguments.of(-1), // maximum int value
        Arguments.of(Integer.MAX_VALUE));
    }

    @Test
    void setClientQueueSizeShouldUpdateGetter() {
        // given
        int expectedSize = 256;
        // when
        appender.setClientQueueSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getClientQueueSize(), "The getter should return the value set via setClientQueueSize");
    }

    @Test
    void setClientQueueSizeAcceptsZeroAndNegativeValues() {
        // given
        int[] testValues = { 0, -1, -100 };
        for (int value : testValues) {
            // when
            appender.setClientQueueSize(value);
            // then
            assertEquals(value, appender.getClientQueueSize(), "Getter should reflect the value set, even if it is zero or negative");
        }
    }

    @ParameterizedTest(name = "clientQueueSize = {0}")
    @MethodSource("typicalPositiveValues")
    void setClientQueueSize_typicalPositiveValues(int clientQueueSize) {
        // when
        appender.setClientQueueSize(clientQueueSize);
        // then
        assertEquals(clientQueueSize, appender.getClientQueueSize(), "The getter should return the value set via setClientQueueSize");
    }

    @ParameterizedTest(name = "clientQueueSize = {0}")
    @MethodSource("boundaryAndSpecialValues")
    void setClientQueueSize_boundaryAndSpecialValues(int clientQueueSize) {
        // when
        appender.setClientQueueSize(clientQueueSize);
        // then
        assertEquals(clientQueueSize, appender.getClientQueueSize(), "The getter should reflect the value set, even for zero, negative or max‑int values");
    }

    @Test
    void setClientQueueSize_repeatedCalls_lastCallWins() {
        // first call
        appender.setClientQueueSize(50);
        assertEquals(50, appender.getClientQueueSize(), "First set should be reflected");
        // second call overwrites the first one
        appender.setClientQueueSize(75);
        assertEquals(75, appender.getClientQueueSize(), "Second set should overwrite the first one");
    }

    @Test
    void getClientQueueSize_beforeAnySetter_returnsDefault() {
        // No call to setClientQueueSize has been made.
        int expectedDefault = AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE;
        assertEquals(expectedDefault, appender.getClientQueueSize(), "Before any setter call the appender should report the default queue size");
    }
}