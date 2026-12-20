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

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getLayout_Test {

    private SMTPAppenderBase<String> appender;

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * used solely for testing the {@code getLayout()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // No special end‑of‑life logic needed for the test.
            return false;
        }

        @Override
        protected void fillBuffer(ch.qos.logback.core.helpers.CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No buffer filling required for this test.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Not used in the current test scenario.
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Not used in the current test scenario.
            return null;
        }

        @Override
        protected void subAppend(ch.qos.logback.core.helpers.CyclicBuffer<String> cb, String eventObject) {
            // Not used in the current test scenario.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was called in future extensions.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void getLayoutReturnsNullWhenNotSet() {
        // Given: a freshly created appender with no layout configured.
        // When:
        Layout<String> result = appender.getLayout();
        // Then:
        assertNull(result, "Layout should be null before any layout is set");
    }

    @Test
    void getLayoutReturnsLayoutSetViaSetter(@Mock Layout<String> mockLayout) {
        // Given: a mock Layout instance.
        // When: we set it on the appender.
        appender.setLayout(mockLayout);
        // Then: getLayout should return the same instance.
        Layout<String> result = appender.getLayout();
        assertSame(mockLayout, result, "getLayout should return the layout that was set via setLayout");
    }

    @Test
    void replaceExistingLayoutWithAnotherInstance(@Mock Layout<String> first, @Mock Layout<String> second) {
        // First assignment
        appender.setLayout(first);
        assertSame(first, appender.getLayout(), "Initial layout should be the first mock");
        // Replacement
        appender.setLayout(second);
        assertSame(second, appender.getLayout(), "After replacement, getLayout must return the second mock");
    }

    @Test
    void setLayoutToNullAfterHavingAValue(@Mock Layout<String> mockLayout) {
        // Assign a non‑null layout first.
        appender.setLayout(mockLayout);
        assertNotNull(appender.getLayout(), "Layout should be non‑null after the first setLayout call");
        // Explicitly clear it.
        appender.setLayout(null);
        assertNull(appender.getLayout(), "Layout should be null after setting it to null");
    }

    @Test
    void idempotentSetSameInstanceTwice(@Mock Layout<String> mockLayout) {
        // First call
        appender.setLayout(mockLayout);
        Layout<String> afterFirst = appender.getLayout();
        // Second call with the same reference
        appender.setLayout(mockLayout);
        Layout<String> afterSecond = appender.getLayout();
        assertSame(afterFirst, afterSecond, "Setting the same Layout instance twice must not change the stored reference");
    }

    @Test
    void setNullThenAssignNewLayout(@Mock Layout<String> mockLayout) {
        // Ensure we start from a clean state.
        appender.setLayout(null);
        assertNull(appender.getLayout(), "Layout should be null after explicit setLayout(null)");
        // Assign a new layout.
        appender.setLayout(mockLayout);
        assertSame(mockLayout, appender.getLayout(), "After assigning a new Layout, getLayout must return that instance");
    }

    @Test
    void layoutUnaffectedByOtherConfigurationSetters(@Mock Layout<String> mockLayout) {
        // Set the layout first.
        appender.setLayout(mockLayout);
        // Invoke a variety of unrelated configuration setters.
        appender.setSubject("Test subject");
        appender.setFrom("sender@example.com");
        appender.setSMTPHost("smtp.example.com");
        appender.setUsername("user");
        appender.setPassword("secret");
        appender.setAsynchronousSending(false);
        // The layout reference must remain unchanged.
        assertSame(mockLayout, appender.getLayout(), "Unrelated setters must not modify the stored layout reference");
    }

    @Test
    void layoutUnaffectedByLifecycleMethods(@Mock Layout<String> mockLayout) {
        // Assign a layout before starting the appender.
        appender.setLayout(mockLayout);
        // start() and stop() are part of the Appender lifecycle; they must not
        // reset the layout field.
        appender.start();
        assertSame(mockLayout, appender.getLayout(), "Layout must survive a call to start()");
        appender.stop();
        assertSame(mockLayout, appender.getLayout(), "Layout must survive a call to stop()");
    }

    @Test
    void layoutUnaffectedByAsynchronousFlagChanges(@Mock Layout<String> mockLayout) {
        appender.setLayout(mockLayout);
        // Flip the asynchronous flag a couple of times.
        appender.setAsynchronousSending(true);
        appender.setAsynchronousSending(false);
        appender.setAsynchronousSending(true);
        appender.setAsynchronousSending(false);
        // The layout reference should still be the original mock.
        assertSame(mockLayout, appender.getLayout(), "Changing the asynchronousSending flag must not affect the layout");
    }
}
