package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setDiscriminator_Test {

    private TestSiftingAppender appender;

    @Mock
    private Discriminator<String> mockDiscriminator;

    /**
     * A very small concrete implementation of {@link SiftingAppenderBase}.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op – not needed for these tests
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // deterministic stub
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            // deterministic stub
            return 0L;
        }
    }

    /**
     * Simple concrete discriminator used for the “normal usage” test.
     */
    private static class TestDiscriminator implements Discriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            return "test";
        }

        @Override
        public String getKey() {
            return "key";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // The base class expects the appender to be started before it can be used
        // in a real scenario, but for testing the setter we do not need to start it.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped in case any internal resources were allocated.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setDiscriminator_assignsProvidedDiscriminator() {
        // GIVEN – a concrete discriminator instance
        TestDiscriminator testDiscriminator = new TestDiscriminator();
        // WHEN
        appender.setDiscriminator(testDiscriminator);
        // THEN
        assertSame(testDiscriminator, appender.getDiscriminator(), "The discriminator set via setDiscriminator should be returned by getDiscriminator");
    }

    @Test
    void setDiscriminator_allowsNullValue() {
        // GIVEN – a previously set discriminator (using the Mockito mock)
        appender.setDiscriminator(mockDiscriminator);
        assertNotNull(appender.getDiscriminator(), "Pre‑condition failed: discriminator should be non‑null before setting it to null");
        // WHEN
        appender.setDiscriminator(null);
        // THEN
        assertNull(appender.getDiscriminator(), "Setting a null discriminator should result in getDiscriminator returning null");
    }
}
