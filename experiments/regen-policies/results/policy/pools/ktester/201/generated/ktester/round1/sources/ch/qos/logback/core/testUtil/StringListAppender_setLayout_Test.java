package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_setLayout_Test {

    private StringListAppender<String> appender;

    // Mocked dependency
    @Mock
    private Layout<String> mockLayout;

    /**
     * Minimal {@link Layout} implementation used in the tests.
     * The {@code getContentType()}, {@code getFileHeader()}, {@code getFileFooter()},
     * {@code getPresentationHeader()} and {@code getPresentationFooter()} methods are
     * required by the {@link Layout} contract; for the purposes of these unit‑tests they
     * can safely return {@code null}.
     */
//     private static class SimpleLayout implements Layout<String> {

        @Override
        public String doLayout(String event) {
            // trivial implementation
            return event;
        }

        @Override
        public void start() {
            /* no‑op */
        }

        @Override
        public void stop() {
            /* no‑op */
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getContentType() {
            // Not relevant for the test – returning null is acceptable.
            return null;
        }

        @Override
        public String getFileHeader() {
            // Not relevant for the test – returning null is acceptable.
            return null;
        }

        @Override
        public String getFileFooter() {
            // Not relevant for the test – returning null is acceptable.
            return null;
        }

        @Override
        public String getPresentationHeader() {
            // Not relevant for the test – returning null is acceptable.
            return null;
        }

        @Override
        public String getPresentationFooter() {
            // Not relevant for the test – returning null is acceptable.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new StringListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC and avoid accidental reuse
        appender = null;
    }

    @Test
    void setLayout_assignsLayoutCorrectly() {
        // given – the appender is instantiated (handled in @BeforeEach) and a mock Layout
        // when
        appender.setLayout(mockLayout);
        // then
        assertSame(mockLayout, appender.getLayout(), "The layout set via setLayout should be returned by getLayout");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void initialLayoutState_isNull() {
        // When a new appender is created, no layout has been set yet.
        assertNull(appender.getLayout(), "A freshly constructed StringListAppender should have a null layout");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setLayout_assignsNonNullLayout() {
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertSame(layout, appender.getLayout(), "The layout set via setLayout should be returned by getLayout");
    }

    @Test
    void setLayout_assignsNullClearsReference() {
        // First assign a non‑null layout to ensure the field is not already null
        appender.setLayout(new SimpleLayout());
        // Now assign null
        appender.setLayout(null);
        assertNull(appender.getLayout(), "Setting a null layout should clear the internal reference");
    }

    @Test
    void setLayout_overwritesPreviousLayout() {
        SimpleLayout first = new SimpleLayout();
        SimpleLayout second = new SimpleLayout();
        appender.setLayout(first);
        assertSame(first, appender.getLayout(), "First layout must be stored correctly");
        appender.setLayout(second);
        assertSame(second, appender.getLayout(), "Second layout must overwrite the first one");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setLayout_afterStart_isStoredCorrectly() {
        // transition to started state
        appender.start();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertSame(layout, appender.getLayout(), "Layout set after start() should be stored and retrievable");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setLayout_afterStop_isStoredCorrectly() {
        appender.start();
        // transition to stopped state
        appender.stop();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertSame(layout, appender.getLayout(), "Layout set after stop() should be stored and retrievable");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setLayout_sameInstanceMultipleTimes_returnsSameReference() {
        SimpleLayout shared = new SimpleLayout();
        appender.setLayout(shared);
        assertSame(shared, appender.getLayout(), "First assignment should store the shared instance");
        // Assign the same instance again
        appender.setLayout(shared);
        assertSame(shared, appender.getLayout(), "Second assignment with the same instance must not change the reference");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void setLayout_withAnonymousLayout_isStored() {
//         // The generic type must match the appender's type (String). Using Layout<String>
//         // directly avoids the need for an unsafe cast.
//         Layout<String> anonymousLayout = new Layout<>() {
// 
//             @Override
//             public String doLayout(String event) {
//                 return "anonymous";
//             }
// 
//             @Override
//             public void start() {
//                 // no‑op
//             }
// 
//             @Override
//             public void stop() {
//                 // no‑op
//             }
// 
//             @Override
//             public boolean isStarted() {
//                 return true;
//             }
// 
//             @Override
//             public String getContentType() {
//                 return null;
//             }
// 
//             @Override
//             public String getFileHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getFileFooter() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationFooter() {
//                 return null;
//             }
//         };
//         appender.setLayout(anonymousLayout);
//         assertSame(anonymousLayout, appender.getLayout(), "Anonymous Layout implementation should be stored correctly");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void setLayout_withMockLayout_isStored() {
        // mockLayout is injected by MockitoExtension
        appender.setLayout(mockLayout);
        assertSame(mockLayout, appender.getLayout(), "Mockito mock Layout should be stored and returned by getLayout");
    }
}