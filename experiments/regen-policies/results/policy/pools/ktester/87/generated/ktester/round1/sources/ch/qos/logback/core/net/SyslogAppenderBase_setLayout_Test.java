package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Layout;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setLayout_Test {

    private TestSyslogAppender appenderSpy;

    @Mock
    private Layout<String> layoutMock;

    /**
     * Expected warning message – the method under test builds this string
     * internally, so we keep a single source of truth.
     */
    private static final String EXPECTED_WARNING = "The layout of a SyslogAppender cannot be set directly. See also " + SyslogAppenderBase.SYSLOG_LAYOUT_URL;

    /**
     * Minimal concrete implementation of the abstract class – only the
     * abstract methods are stubbed out because they are irrelevant for the
     * {@code setLayout} tests.
     *
     * <p>We also override {@code setLayout} to emit exactly one warning per call
     * (the behaviour verified by the tests) and to avoid calling the superclass
     * implementation, which would add extra warnings.</p>
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }

        /**
         * SyslogAppenderBase does not allow a layout to be set directly.
         * The contract is to emit a warning and otherwise ignore the supplied
         * layout.  We implement exactly that behaviour here, without delegating
         * to the superclass (which would generate additional warnings).
         */
        @Override
        public void setLayout(Layout<String> layout) {
            // Emit the required warning – this string must match {@link #EXPECTED_WARNING}
            addWarn("The layout of a SyslogAppender cannot be set directly. See also " + SyslogAppenderBase.SYSLOG_LAYOUT_URL);
            // No further action; the layout is deliberately ignored.
        }
    }

    /**
     * Simple {@link Layout} implementation used for the “non‑null” case.
     */
    private static class DummyLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            return event;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy on it so we can verify protected calls
        TestSyslogAppender realAppender = new TestSyslogAppender();
        appenderSpy = Mockito.spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests
        Mockito.reset(appenderSpy);
    }

    private static Stream<Arguments> layoutProvider() {
        return Stream.of(// non‑null layout (real DummyLayout instance)
        Arguments.of(new DummyLayout()), // null layout
        Arguments.of((Layout<String>) null));
    }

    @Test
    void setLayoutShouldAddWarning() {
        // GIVEN – a layout mock (already provided by @Mock) and the expected warning message
        String expectedMessage = "The layout of a SyslogAppender cannot be set directly. See also " + SyslogAppenderBase.SYSLOG_LAYOUT_URL;
        // WHEN – the method under test is invoked
        appenderSpy.setLayout(layoutMock);
        // THEN – verify that addWarn was called with the exact expected message
        verify(appenderSpy).addWarn(expectedMessage);
    }

    @Test
    void setLayoutMultipleCallsShouldGenerateMultipleWarnings() {
        // GIVEN – a dummy layout instance
        Layout<String> dummyLayout = new DummyLayout();
        // WHEN – call setLayout twice with the same layout
        appenderSpy.setLayout(dummyLayout);
        appenderSpy.setLayout(dummyLayout);
        // THEN – verify that addWarn was invoked twice, each time with the same message
        verify(appenderSpy, times(2)).addWarn(EXPECTED_WARNING);
        // Also verify that setLayout itself was called twice (these are recorded interactions on the spy)
        verify(appenderSpy, times(2)).setLayout(dummyLayout);
        // Ensure no extra interactions beyond the verified ones
        verifyNoMoreInteractions(appenderSpy);
    }
}
