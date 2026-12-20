package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setBacklog_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation AbstractServerSocketAppender_setBacklog_Test{@link AbstractServerSocketAppender}
     * required for testing the {@code setBacklog} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // No-arg constructor – the superclass does not declare a public one,
        // but the default constructor is sufficient for this test.
        TestAppender() {
            // No additional initialization required.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Return a dummy transformer; it is never used in these tests.
            return event -> new byte[0];
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No processing needed for the backlog tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        appender = null;
    }

    /**
     * Supplies a range of backlog values, covering typical, boundary and extreme cases.
     */
    private static Stream<Arguments> backlogValuesProvider() {
        return Stream.of(// typical positive value
        Arguments.of(10, 10), // zero (allowed)
        Arguments.of(0, 0), // negative value (allowed)
        Arguments.of(-5, -5), // maximum int value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    @Test
    void backlogShouldDefaultToConstant() {
        // By default the backlog field is initialized to DEFAULT_BACKLOG.
        assertEquals(AbstractServerSocketAppender.DEFAULT_BACKLOG, appender.getBacklog(), "Default backlog should match the constant value");
    }

    @Test
    void setBacklogShouldUpdateInternalState() {
        int newBacklog = 200;
        appender.setBacklog(newBacklog);
        assertEquals(newBacklog, appender.getBacklog(), "Backlog getter should return the value set via setBacklog()");
    }

    @Test
    void setBacklogAcceptsNegativeValues() {
        // The class does not enforce a range, so negative values are allowed.
        int negativeBacklog = -10;
        appender.setBacklog(negativeBacklog);
        assertEquals(negativeBacklog, appender.getBacklog(), "Backlog getter should return the negative value that was set");
    }

    /**
     * Parameterized test that checks {@link AbstractServerSocketAppender#setBacklog(int)}
     * stores the supplied value and that {@link AbstractServerSocketAppender#getBacklog()}
     * returns it unchanged.
     *
     * @param input    the backlog value passed to {@code setBacklog}
     * @param expected the value expected from {@code getBacklog}
     */
    @ParameterizedTest(name = "setBacklog({0}) → getBacklog() == {1}")
    @MethodSource("backlogValuesProvider")
    void setBacklogUpdatesInternalState(int input, int expected) {
        appender.setBacklog(input);
        assertEquals(expected, appender.getBacklog(), () -> "Backlog getter should return the value set via setBacklog(" + input + ")");
    }
}
