package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setAppenderFactory_Test {

    private TestSiftingAppender appender;

    @Mock
    private AppenderFactory<String> mockFactory;

    /**
     * Concrete subclass needed because SiftingAppenderBase is abstract.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op for testing
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }
    }

    /**
     * Simple AppenderFactory implementation used in the “basic assignment” tests.
     */
    private static class TestAppenderFactory implements AppenderFactory<String> {

        @Override
        public Appender<String> buildAppender(Context context, String discriminatingValue) {
            // The factory is never exercised by the tests – returning null is sufficient.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // Ensure the appender is in a clean state before each test.
        // just in case start() was called elsewhere
        appender.stop();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock and stop the appender to avoid side effects.
        reset(mockFactory);
        appender.stop();
    }

    /**
     * Verify that {@code setAppenderFactory} stores the supplied factory
     * in the internal {@code appenderFactory} field.
     */
    @Test
    void setAppenderFactory_assignsFactory() throws Exception {
        // WHEN
        appender.setAppenderFactory(mockFactory);
        // THEN – use reflection because the field has package‑private visibility
        Field f = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        f.setAccessible(true);
        Object stored = f.get(appender);
        assertSame(mockFactory, stored, "AppenderFactory should be stored unchanged");
    }

    /**
     * Verify that passing {@code null} clears the previously stored factory.
     */
    @Test
    void setAppenderFactory_nullClearsFactory() throws Exception {
        // GIVEN a non‑null factory already set
        appender.setAppenderFactory(mockFactory);
        Field f = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        f.setAccessible(true);
        assertNotNull(f.get(appender));
        // WHEN
        appender.setAppenderFactory(null);
        // THEN
        assertNull(f.get(appender), "AppenderFactory should be null after setting null");
    }

    /**
     * Ensure that a subsequent call to {@code setAppenderFactory} overwrites the previous value.
     */
    @Test
    void setAppenderFactory_overwritesPreviousFactory() throws Exception {
        // GIVEN two distinct factories
        AppenderFactory<String> firstFactory = new TestAppenderFactory();
        AppenderFactory<String> secondFactory = new TestAppenderFactory();
        // First assignment
        appender.setAppenderFactory(firstFactory);
        Field f = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        f.setAccessible(true);
        assertSame(firstFactory, f.get(appender), "First factory should be stored");
        // WHEN the second factory is set
        appender.setAppenderFactory(secondFactory);
        // THEN the field must reference the second factory, not the first one
        Object stored = f.get(appender);
        assertSame(secondFactory, stored, "Second factory should overwrite the first");
        assertNotSame(firstFactory, stored, "Stored factory must not be the first one");
    }
}
