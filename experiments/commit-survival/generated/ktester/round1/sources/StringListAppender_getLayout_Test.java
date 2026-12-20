package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class StringListAppender_getLayout_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> layoutMock;

    /**
     * Minimal {@link Layout} implementation used for testing.
     */
    private static class SimpleLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            // trivial implementation
            return event;
        }

        @Override
        public String getContentType() {
            return "text/plain";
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
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }
    }

    /**
     * Another minimal {@link Layout} implementation to differentiate from {@link SimpleLayout}.
     */
    private static class AnotherLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            return "[" + event + "]";
        }

        @Override
        public String getContentType() {
            return "text/plain";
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
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup references
        appender = null;
    }

    @Test
    void getLayout_ReturnsNull_WhenLayoutNotSet() {
        // given – appender is freshly created and no layout has been set
        // when
        Layout<String> result = appender.getLayout();
        // then
        assertNull(result, "Layout should be null before it is set");
    }

    @Test
    void getLayout_ReturnsSameInstance_AsSetViaSetLayout() {
        // given
        appender.setLayout(layoutMock);
        // when
        Layout<String> result = appender.getLayout();
        // then
        assertSame(layoutMock, result, "getLayout should return the layout that was set");
    }

    @Test
    void getLayout_RemainsSame_AfterStart() {
        // given
        SimpleLayout simple = new SimpleLayout();
        appender.setLayout(simple);
        // when
        // start should not affect the layout reference
        appender.start();
        Layout<String> result = appender.getLayout();
        // then
        assertSame(simple, result, "Layout must stay the same after start()");
    }

    @Test
    void getLayout_RemainsSame_AfterStop() {
        // given
        SimpleLayout simple = new SimpleLayout();
        appender.setLayout(simple);
        // when
        // stop should not affect the layout reference
        appender.stop();
        Layout<String> result = appender.getLayout();
        // then
        assertSame(simple, result, "Layout must stay the same after stop()");
    }

    @Test
    void getLayout_ReflectsMostRecentSetLayout_WhenCalledTwice() {
        // given
        SimpleLayout first = new SimpleLayout();
        AnotherLayout second = new AnotherLayout();
        appender.setLayout(first);
        // when
        appender.setLayout(second);
        Layout<String> result = appender.getLayout();
        // then
        assertSame(second, result, "The most recent Layout should be returned");
    }

    @Test
    void getLayout_ReturnsNull_AfterSettingNull() {
        // given
        SimpleLayout simple = new SimpleLayout();
        appender.setLayout(simple);
        // when
        // clear the layout
        appender.setLayout(null);
        Layout<String> result = appender.getLayout();
        // then
        assertNull(result, "Layout should be null after setLayout(null)");
    }

    @Test
    void getLayout_ReturnsMockInstance_WhenMockIsProvided() {
        // given – layoutMock is injected by MockitoExtension
        appender.setLayout(layoutMock);
        // when
        Layout<String> result = appender.getLayout();
        // then
        assertSame(layoutMock, result, "The mock Layout must be returned unchanged");
    }

    @Test
    void getLayout_IdempotentWhenNeverSet() {
        // given – fresh appender, no layout ever set
        // when
        Layout<String> firstCall = appender.getLayout();
        Layout<String> secondCall = appender.getLayout();
        // then
        assertNull(firstCall, "First call should return null");
        assertNull(secondCall, "Second call should also return null");
    }

    @Test
    void getLayout_UsesSecondInstance_WhenSameConcreteTypeSetTwice() {
        // given
        SimpleLayout first = new SimpleLayout();
        // distinct instance
        SimpleLayout second = new SimpleLayout();
        appender.setLayout(first);
        // when
        appender.setLayout(second);
        Layout<String> result = appender.getLayout();
        // then
        assertSame(second, result, "The second SimpleLayout instance should overwrite the first");
    }
}
