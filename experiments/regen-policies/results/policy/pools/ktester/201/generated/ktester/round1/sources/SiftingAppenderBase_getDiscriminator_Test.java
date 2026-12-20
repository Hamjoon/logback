package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getDiscriminator_Test {

    /**
     * Instance under test.
     */
    private TestSiftingAppender appender;

    /**
     * Mocked discriminator supplied to the appender.
     */
    @Mock
    private Discriminator<String> mockDiscriminator;

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase}.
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
            return 0L;
        }
    }

    /**
     * Simple concrete {@link Discriminator} used for the “real object” test case.
     * It only stores a key and returns a constant discriminating value.
     */
    private static class TestDiscriminator implements Discriminator<String> {

        private final String key;

        TestDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // For the purpose of this test the actual value is irrelevant.
            return "constant";
        }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // By default the discriminator field is null; we set it explicitly in
        // the relevant test cases.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any
        // internal resources it might have allocated (e.g., threads, trackers).
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void getDiscriminator_returnsNullWhenNotSet() {
        // Given: a newly created appender with no discriminator set.
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertNull(result, "Discriminator should be null if it has not been set");
    }

    @Test
    void getDiscriminator_returnsPreviouslySetInstance() {
        // Given: a discriminator mock is set on the appender.
        appender.setDiscriminator(mockDiscriminator);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertSame(mockDiscriminator, result, "getDiscriminator() should return the instance that was set via setDiscriminator()");
    }

    @Test
    void getDiscriminator_returnsPreviouslySetMockInstance() {
        // Given: a discriminator mock is set on the appender.
        appender.setDiscriminator(mockDiscriminator);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertSame(mockDiscriminator, result, "getDiscriminator() should return the instance that was set via setDiscriminator()");
    }

    @Test
    void getDiscriminator_returnsNullAfterSettingNull() {
        // Given: the discriminator is explicitly set to null.
        appender.setDiscriminator(null);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertNull(result, "Discriminator should be null after setDiscriminator(null) is called");
    }

    @Test
    void getDiscriminator_returnsCustomTestDiscriminatorInstance() {
        // Given: a concrete TestDiscriminator with a specific key.
        TestDiscriminator testDiscriminator = new TestDiscriminator("key");
        appender.setDiscriminator(testDiscriminator);
        // When:
        Discriminator<String> result = appender.getDiscriminator();
        // Then:
        assertSame(testDiscriminator, result, "getDiscriminator() should return the same TestDiscriminator instance that was set");
        // Additional sanity check on the key to ensure the object is the expected one.
        assertEquals("key", result.getKey(), "The returned discriminator should expose the key it was constructed with");
    }
}
