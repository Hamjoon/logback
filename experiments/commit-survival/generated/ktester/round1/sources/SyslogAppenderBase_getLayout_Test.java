package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getLayout_Test {

    private TestSyslogAppender appender;

    @Mock
    private Layout<String> mockLayout;

    /**
     * A simple concrete implementation of {@link SyslogAppenderBase} for testing purposes.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // Not needed for the getLayout() tests.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for the getLayout() tests.
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the getLayout() tests.
            return 0;
        }
    }

    /**
     * Subclass that allows us to control the layout returned by {@code buildLayout()}.
     */
    private abstract static class ConfigurableAppender extends SyslogAppenderBase<String> {

        @Override
        public SyslogOutputStream createOutputStream() {
            // not needed for layout tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not needed for layout tests
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any potential resources.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getLayout_returnsNullWhenNotSet() {
        // GIVEN – the appender has just been instantiated and no layout has been assigned.
        // WHEN
        Layout<String> result = appender.getLayout();
        // THEN
        assertNull(result, "Layout should be null before any call to setLayout()");
    }

    @Test
    void getLayout_returnsLayoutPreviouslySet() {
        // GIVEN – a mock layout is injected via the public setter.
        appender.setLayout(mockLayout);
        // WHEN
        Layout<String> result = appender.getLayout();
        // THEN
        assertSame(mockLayout, result, "getLayout() should return the layout that was set via setLayout()");
    }

    @Test
    void getLayout_isBuiltDuringStartWhenNoLayoutWasSet() {
        // GIVEN – an appender whose buildLayout() returns a mock layout.
        Layout<String> builtLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return builtLayout;
            }
        };
        // WHEN – start() triggers layout creation.
        a.start();
        // THEN – getLayout() returns the layout produced by buildLayout().
        assertSame(builtLayout, a.getLayout(), "Layout built by buildLayout() should be returned after start()");
    }

    @Test
    void getLayout_reflectsExplicitNullAfterStart() {
        // GIVEN – an appender that builds a layout during start().
        Layout<String> builtLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return builtLayout;
            }
        };
        // layout is now set
        a.start();
        // WHEN – the layout is cleared explicitly.
        a.setLayout(null);
        // THEN – getLayout() must return null.
        assertNull(a.getLayout(), "Layout should be null after explicit setLayout(null)");
    }

    @Test
    void getLayout_preservesPreSetLayoutWhenBuildLayoutReturnsNull() {
        // GIVEN – buildLayout() returns null, but a layout is set before start().
        Layout<String> preSetLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                // simulate a subclass that does not provide a default layout
                return null;
            }
        };
        a.setLayout(preSetLayout);
        // WHEN
        a.start();
        // THEN – the pre‑set layout is retained.
        assertSame(preSetLayout, a.getLayout(), "Pre‑set layout must not be replaced when buildLayout() returns null");
    }

    @Test
    void getLayout_usesLastLayoutWhenSetMultipleTimesBeforeStart() {
        // GIVEN – two distinct mock layouts.
        Layout<String> firstLayout = mock(Layout.class);
        Layout<String> secondLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                // avoid overwriting the manually set layout
                return null;
            }
        };
        // WHEN – setLayout is called twice before start().
        a.setLayout(firstLayout);
        a.setLayout(secondLayout);
        a.start();
        // THEN – the second (last) layout is retained.
        assertSame(secondLayout, a.getLayout(), "The last layout supplied before start() should be the one returned");
    }

    @Test
    void getLayout_handlesNullThenNonNullSetBeforeStart() {
        // GIVEN – a layout that will be set after a null assignment.
        Layout<String> finalLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                // ensure start() does not create a different layout
                return null;
            }
        };
        // WHEN – setLayout(null) followed by setLayout(non‑null) before start().
        a.setLayout(null);
        a.setLayout(finalLayout);
        a.start();
        // THEN – the non‑null layout is the one returned.
        assertSame(finalLayout, a.getLayout(), "After a null assignment, the subsequent non‑null layout must be retained");
    }

    @Test
    void getLayout_preservesPreConfiguredLayoutEvenIfBuildLayoutCreatesAnother() {
        // GIVEN – buildLayout() would create an auto layout, but a custom layout is set beforehand.
        Layout<String> autoLayout = mock(Layout.class);
        Layout<String> preConfigured = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return autoLayout;
            }
        };
        a.setLayout(preConfigured);
        // WHEN
        a.start();
        // THEN – the pre‑configured layout should win over the auto‑created one.
        assertSame(preConfigured, a.getLayout(), "Existing layout must not be overwritten by the layout returned from buildLayout()");
    }

    @Test
    void getLayout_isNotClearedByStop() {
        // GIVEN – an appender that builds a layout during start().
        Layout<String> builtLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return builtLayout;
            }
        };
        // layout is now set
        a.start();
        // WHEN – the appender is stopped.
        a.stop();
        // THEN – the layout reference remains unchanged.
        assertSame(builtLayout, a.getLayout(), "Stopping the appender must not clear the layout reference");
    }
}
