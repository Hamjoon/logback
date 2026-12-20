package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setAppenderFactory_Test {

    private TestSiftingAppender appender;

    @Mock
    private AppenderFactory<String> mockFactory;

    /**
     * Minimal concrete implementation of the abstract {@link SiftingAppenderBase}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op – not needed for these tests
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return 0L;
        }
    }

    /**
     * A tiny {@link AppenderFactory} implementation used for the non‑null test case.
     */
    private static class TestAppenderFactory implements AppenderFactory<String> {

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) {
            // Return null – the factory is not exercised beyond being stored.
            return null;
        }

        // The AppenderFactory interface does not declare a stop() method,
        // so we omit the @Override annotation here.
        public void stop() {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSiftingAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void setAppenderFactory_assignsFactoryCorrectly() {
        // GIVEN – a mock AppenderFactory (already provided by @Mock)
        // WHEN – the factory is set on the appender
        appender.setAppenderFactory(mockFactory);
        // THEN – the internal field should reference the same instance.
        // The field is package‑private, and the test resides in the same package,
        // so we can access it directly.
        assertSame(mockFactory, appender.appenderFactory, "AppenderFactory should be stored unchanged in the appender");
    }

    /**
     * Verify that calling {@code setAppenderFactory} with {@code null}
     * clears the {@code appenderFactory} field without throwing any exception.
     */
    @Test
    void setAppenderFactory_nullFactory_clearsReference() {
        // GIVEN – the appender already has a non‑null factory (to ensure the
        //          field is overwritten)
        appender.setAppenderFactory(new TestAppenderFactory());
        // WHEN – a null factory is set
        appender.setAppenderFactory(null);
        // THEN – the field must be null
        assertNull(appender.appenderFactory, "AppenderFactory should be null after setting a null value");
    }
}
