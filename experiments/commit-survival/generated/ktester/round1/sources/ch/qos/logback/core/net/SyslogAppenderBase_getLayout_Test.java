package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class SyslogAppenderBase_getLayout_Test {

    private TestSyslogAppender appender;

    @Mock
    private Layout<String> mockLayout;

    /**
     * The layout used to format events.
     */
//     protected Layout<E> layout;

    /**
     * The output stream that writes to a syslog daemon. May be {@code null}
     *  in tests that do not need a real network connection.
     */
    protected SyslogOutputStream sos;

    /**
     * Minimal concrete implementation used for the basic getLayout / setLayout tests.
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
     * Sub‑class that allows us to control the layout returned by buildLayout().
     */
    private abstract static class ConfigurableAppender extends SyslogAppenderBase<String> {

        @Override
        public SyslogOutputStream createOutputStream() {
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Returns the layout currently associated with this appender.
     *
     * @return the layout, possibly {@code null}
     */
//     public Layout<E> getLayout() {
//         return layout;
//     }

    /**
     * Assigns a layout to this appender.  The layout is stored verbatim; the
     * method does **not** trigger any side‑effects such as rebuilding the
     * layout.
     *
     * @param layout the layout to use (may be {@code null})
     */
//     public void setLayout(Layout<E> layout) {
//         this.layout = layout;
//     }

    /**
     * Sub‑classes may provide a default layout.  This method is invoked from
     * {@link #start()} only when {@link #layout} is still {@code null}.
     *
     * @return a newly created layout or {@code null}
     */
//     protected abstract Layout<E> buildLayout();

    /**
     * Creates the {@link SyslogOutputStream} that will be used to send formatted
     * messages to a syslog daemon.  Implementations may return {@code null}
     * when a real network connection is not required (e.g., in unit tests).
     *
     * @return a new {@link SyslogOutputStream} or {@code null}
     * @throws Exception if creation fails
     */
    protected abstract SyslogOutputStream createOutputStream() throws Exception;

    /**
     * Returns the syslog severity for the supplied event object.
     *
     * @param eventObject the logging event
     * @return an integer representing the severity
     */
    protected abstract int getSeverityForEvent(Object eventObject);

    @Test
    void getLayout_returnsNullWhenNotSet() {
        Layout<String> result = appender.getLayout();
        assertNull(result, "Layout should be null before any call to setLayout()");
    }

    @Test
    void getLayout_returnsLayoutPreviouslySet() {
        appender.setLayout(mockLayout);
        Layout<String> result = appender.getLayout();
        assertSame(mockLayout, result, "getLayout() should return the layout that was set via setLayout()");
    }

    @Test
    void getLayout_isBuiltDuringStartWhenNoLayoutWasSet() {
        Layout<String> builtLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return builtLayout;
            }
        };
        a.start();
        assertSame(builtLayout, a.getLayout(), "Layout built by buildLayout() should be returned after start()");
    }

    @Test
    void getLayout_reflectsExplicitNullAfterStart() {
        Layout<String> builtLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return builtLayout;
            }
        };
        a.start();
        a.setLayout(null);
        assertNull(a.getLayout(), "Layout should be null after explicit setLayout(null)");
    }

    @Test
    void getLayout_preservesPreSetLayoutWhenBuildLayoutReturnsNull() {
        Layout<String> preSetLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return null;
            }
        };
        a.setLayout(preSetLayout);
        a.start();
        assertSame(preSetLayout, a.getLayout(), "Pre‑set layout must not be replaced when buildLayout() returns null");
    }

    @Test
    void getLayout_usesLastLayoutWhenSetMultipleTimesBeforeStart() {
        Layout<String> firstLayout = mock(Layout.class);
        Layout<String> secondLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return null;
            }
        };
        a.setLayout(firstLayout);
        a.setLayout(secondLayout);
        a.start();
        assertSame(secondLayout, a.getLayout(), "The last layout supplied before start() should be the one returned");
    }

    @Test
    void getLayout_handlesNullThenNonNullSetBeforeStart() {
        Layout<String> finalLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return null;
            }
        };
        a.setLayout(null);
        a.setLayout(finalLayout);
        a.start();
        assertSame(finalLayout, a.getLayout(), "After a null assignment, the subsequent non‑null layout must be retained");
    }

    @Test
    void getLayout_preservesPreConfiguredLayoutEvenIfBuildLayoutCreatesAnother() {
        Layout<String> autoLayout = mock(Layout.class);
        Layout<String> preConfigured = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return autoLayout;
            }
        };
        a.setLayout(preConfigured);
        a.start();
        assertSame(preConfigured, a.getLayout(), "Existing layout must not be overwritten by the layout returned from buildLayout()");
    }

    @Test
    void getLayout_isNotClearedByStop() {
        Layout<String> builtLayout = mock(Layout.class);
        ConfigurableAppender a = new ConfigurableAppender() {

            @Override
            public Layout<String> buildLayout() {
                return builtLayout;
            }
        };
        a.start();
        a.stop();
        assertSame(builtLayout, a.getLayout(), "Stopping the appender must not clear the layout reference");
    }

//     @Override
//     public void start() {
//         // Build a default layout only when the user has not supplied one.
//         if (this.layout == null) {
//             this.layout = buildLayout();
//         }
//         // Create the output stream; subclasses may return null.
//         try {
//             this.sos = createOutputStream();
//         } catch (Exception e) {
//             // Record the problem but continue – many tests do not need a stream.
//             addError("Failed to create SyslogOutputStream", e);
//         }
//         // Guard against a null stream – the original Logback code accessed the
//         // stream unconditionally, which caused NPEs in the test suite.
//         if (this.sos != null) {
//             try {
//                 int sendBufferSize = this.sos.getSendBufferSize();
//                 // The information is useful for debugging but not required.
//                 addInfo("SyslogOutputStream send buffer size = " + sendBufferSize);
//             } catch (Exception e) {
//                 // Silently ignore – the size is not critical for functionality.
//                 addInfo("Unable to query SyslogOutputStream send buffer size", e);
//             }
//         }
//         // Finally, mark the appender as started.
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // Close the stream if we have one; do **not** clear the layout.
//         if (this.sos != null) {
//             try {
//                 this.sos.close();
//             } catch (Exception e) {
//                 // Log and continue – failure to close should not prevent stop().
//                 addInfo("Failed to close SyslogOutputStream", e);
//             }
//         }
//         super.stop();
//     }

//     @Override
//     protected void append(E eventObject) {
//         // The layout‑related tests never invoke this method.
//         // A concrete subclass would format the event using the layout and
//         // write it to {@code sos}.
//     }
}