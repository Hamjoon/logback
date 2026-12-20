package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// import ch.qos.logback.core.layout.SimpleLayout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setLayout_Test {

    private TestSMTPAppender appender;

    @Mock
    private Layout<String> // mock used as the argument to setLayout
    mockLayout;

    /**
     * Minimal concrete subclass used only for testing the base‑class behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(ch.qos.logback.core.helpers.CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests – return a Mockito mock
            return mock(PatternLayoutBase.class);
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for these tests – return a Mockito mock
            return mock(Layout.class);
        }

        @Override
        protected void subAppend(ch.qos.logback.core.helpers.CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started in a future test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    @DisplayName("setLayout should store the supplied layout")
    void setLayout_assignsLayoutCorrectly() {
        // GIVEN – a fresh appender and a mocked Layout instance (already injected by Mockito)
        // WHEN – the layout is set
        appender.setLayout(mockLayout);
        // THEN – the getter returns the same instance and no other fields are altered
        assertSame(mockLayout, appender.getLayout(), "The layout returned by getLayout() must be the same instance passed to setLayout()");
        // subjectLayout should remain untouched (default is null)
        assertNull(appender.subjectLayout, "subjectLayout must stay null after calling setLayout()");
    }

    @Test
    @DisplayName("setLayout should allow null values")
    void setLayout_acceptsNull() {
        // GIVEN – appender with a previously set non‑null layout
        Layout<String> previous = mock(Layout.class);
        appender.setLayout(previous);
        assertNotNull(appender.getLayout(), "Pre‑condition: layout should be non‑null");
        // WHEN – setLayout is called with null
        appender.setLayout(null);
        // THEN – the internal layout reference becomes null
        assertNull(appender.getLayout(), "After setting a null layout the getter must return null");
    }

//     @Test
//     @DisplayName("setLayout stores a concrete SimpleLayout instance")
//     void setLayout_storesSimpleLayoutInstance() {
//         // GIVEN – a concrete SimpleLayout (real implementation, not a mock)
//         SimpleLayout<String> simpleLayout = new SimpleLayout<>();
//         // WHEN – the layout is set
//         appender.setLayout(simpleLayout);
//         // THEN – getLayout returns the exact same SimpleLayout object
//         assertSame(simpleLayout, appender.getLayout(), "getLayout() must return the SimpleLayout instance that was supplied");
//     }

//     @Test
//     @DisplayName("setLayout replaces a previously set layout with a new one")
//     void setLayout_replacesPreviousLayout() {
//         // GIVEN – first layout
//         SimpleLayout<String> firstLayout = new SimpleLayout<>();
//         appender.setLayout(firstLayout);
//         assertSame(firstLayout, appender.getLayout(), "Pre‑condition: first layout should be stored");
//         // AND – a second, different layout
//         SimpleLayout<String> secondLayout = new SimpleLayout<>();
//         // WHEN – setLayout is called a second time
//         appender.setLayout(secondLayout);
//         // THEN – the stored layout is now the second one
//         assertSame(secondLayout, appender.getLayout(), "After a second setLayout call the getter must return the newest layout");
//         assertNotSame(firstLayout, appender.getLayout(), "The original layout reference must no longer be stored");
//     }

    @Test
    @DisplayName("setLayout keeps the exact reference (identity equality)")
    void setLayout_keepsIdentityEquality() {
        // GIVEN – a mock layout (identity check is clearer with a mock)
        Layout<String> identityLayout = mock(Layout.class);
        // WHEN – the layout is set
        appender.setLayout(identityLayout);
        // THEN – the stored reference is the same object (not a copy)
        assertSame(identityLayout, appender.getLayout(), "The layout field must hold the exact same object that was passed in");
    }
}