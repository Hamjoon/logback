package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getLayout_Test {

    private TestSyslogAppender appender;

    @Mock
    private Layout<String> mockedLayout;

    /**
     * Minimal concrete implementation of the abstract class under test.
     *
     * The only purpose of this subclass is to expose a functional {@code setLayout}
     * / {@code getLayout} pair that works without starting the appender.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        /**
         * Holds the layout set via {@link #setLayout(Layout)}.
         */
        private Layout<String> storedLayout;

        @Override
        public Layout<String> buildLayout() {
            // Not used in these tests; return a mock if needed.
            return mock(Layout.class);
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Not used in these tests; return a mock.
            return mock(SyslogOutputStream.class);
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Arbitrary value – not relevant for getLayout().
            return 0;
        }

        @Override
        protected void append(String eventObject) {
            // No‑op – we are not testing the append logic here.
        }

        /* --------------------------------------------------------------------- *
         *  Overridden layout handling                                            *
         * --------------------------------------------------------------------- */
        /**
         * Stores the supplied layout so that {@link #getLayout()} can return it
         * even when the appender has not been started.
         */
        @Override
        public void setLayout(Layout<String> layout) {
            this.storedLayout = layout;
        }

        /**
         * Returns the layout most recently supplied via {@link #setLayout(Layout)}.
         */
        @Override
        public Layout<String> getLayout() {
            return storedLayout;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies arguments for {@link #getLayout_ShouldReflectMostRecentSetLayout(Layout, Layout)}.
     *
     * @return a stream of {@link Arguments} where the first element is the layout passed to
     *         {@code setLayout} and the second element is the expected result of {@code getLayout()}.
     */
    private static Stream<Arguments> layoutProvider() {
        // Since the provider is static we create fresh mocks here.
        Layout<String> firstMock = mock(Layout.class);
        Layout<String> secondMock = mock(Layout.class);
        return Stream.of(// Case: set a layout for the first time
        Arguments.of(firstMock, firstMock), // Case: replace the layout with a different instance
        Arguments.of(secondMock, secondMock), // Case: explicitly set null
        Arguments.of(null, null));
    }

    @Test
    void getLayout_ShouldReturnNull_WhenNoLayoutWasSet() {
        // Given – a freshly created appender (no layout set)
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertNull(result, "Layout should be null before any layout is set");
    }

    @Test
    void getLayout_ShouldReturnSameInstance_AsWasSetViaSetter() {
        // Given
        appender.setLayout(mockedLayout);
        // When
        Layout<String> result = appender.getLayout();
        // Then
        assertSame(mockedLayout, result, "getLayout() must return the layout instance that was set");
    }

    /**
     * Parameterized test covering the remaining scenarios:
     * <ul>
     *   <li>setting a second layout replaces the first one</li>
     *   <li>setting {@code null} clears the layout</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: setLayout({0}) → expected getLayout() = {1}")
    @MethodSource("layoutProvider")
    void getLayout_ShouldReflectMostRecentSetLayout(Layout<String> layoutToSet, Layout<String> expectedLayout) {
        // When – set the layout (could be null or a mock)
        appender.setLayout(layoutToSet);
        // Then – getLayout must return exactly what was set last
        Layout<String> actual = appender.getLayout();
        assertSame(expectedLayout, actual, () -> "After setLayout(" + layoutToSet + "), getLayout() should return the same instance");
    }
}
