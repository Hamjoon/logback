package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setDiscriminator_Test {

    /**
     * Concrete instance of the abstract class under test.
     */
    private SiftingAppenderBase<String> appender;

    /**
     * Mocked discriminator used in the tests.
     */
    @Mock
    private Discriminator<String> mockDiscriminator;

    /**
     * A very small, self‑contained implementation of {@link Discriminator}
     * used only for the purpose of these unit tests.
     *
     * @param <E> the type of the logging event
     */
    static class SimpleDiscriminator<E> implements Discriminator<E> {

        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        @Override
        public String getDiscriminatingValue(E event) {
            // For test purposes we simply return the configured key.
            return key;
        }

        @Override
        public String getKey() {
            return key;
        }

        // LifeCycle methods – trivial implementations for the test.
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
        // Create a minimal concrete implementation of the abstract class.
        appender = new SiftingAppenderBase<String>() {

            @Override
            protected void append(String event) {
                // No‑op – not needed for setDiscriminator tests.
            }

            @Override
            protected boolean eventMarksEndOfLife(String event) {
                // simple deterministic value.
                return false;
            }

            @Override
            protected long getTimestamp(String event) {
                return System.currentTimeMillis();
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void setDiscriminator_assignsProvidedDiscriminator() {
        // GIVEN – a mock discriminator (already injected by @Mock)
        // WHEN
        appender.setDiscriminator(mockDiscriminator);
        // THEN
        assertSame(mockDiscriminator, appender.getDiscriminator(), "The discriminator set via setDiscriminator should be returned by getDiscriminator");
    }

    @Test
    void setDiscriminator_allowsNullValue() {
        // GIVEN – the appender already has a non‑null discriminator
        appender.setDiscriminator(mockDiscriminator);
        assertNotNull(appender.getDiscriminator(), "Pre‑condition: discriminator should be non‑null");
        // WHEN
        appender.setDiscriminator(null);
        // THEN
        assertNull(appender.getDiscriminator(), "Setting a null discriminator should result in a null value being returned");
    }

    /**
     * Verify that a non‑null {@link SimpleDiscriminator} instance is stored
     * correctly and can be retrieved via {@code getDiscriminator()}.
     */
    @Test
    void setDiscriminator_storesSimpleDiscriminator() {
        // GIVEN
        SimpleDiscriminator<String> simpleDiscriminator = new SimpleDiscriminator<>("key");
        // WHEN
        appender.setDiscriminator(simpleDiscriminator);
        // THEN
        assertSame(simpleDiscriminator, appender.getDiscriminator(), "The same SimpleDiscriminator instance should be returned after setting it");
    }

    /**
     * Ensure that passing {@code null} clears the previously stored
     * discriminator.
     */
    @Test
    void setDiscriminator_clearsWhenNullProvided() {
        // GIVEN – a previously set discriminator
        SimpleDiscriminator<String> first = new SimpleDiscriminator<>("first");
        appender.setDiscriminator(first);
        assertNotNull(appender.getDiscriminator(), "Pre‑condition: discriminator should be non‑null");
        // WHEN
        appender.setDiscriminator(null);
        // THEN
        assertNull(appender.getDiscriminator(), "After setting null, getDiscriminator() must return null");
    }

    /**
     * Test that calling {@code setDiscriminator()} more than once overwrites
     * the previously stored discriminator with the most recent one.
     */
    @Test
    void setDiscriminator_overwritesPreviousDiscriminator() {
        // GIVEN – two distinct discriminators
        SimpleDiscriminator<String> firstDiscriminator = new SimpleDiscriminator<>("first");
        SimpleDiscriminator<String> secondDiscriminator = new SimpleDiscriminator<>("second");
        // WHEN – set the first one
        appender.setDiscriminator(firstDiscriminator);
        assertSame(firstDiscriminator, appender.getDiscriminator(), "First discriminator should be stored after first call");
        // WHEN – set the second one
        appender.setDiscriminator(secondDiscriminator);
        // THEN – the second discriminator replaces the first
        assertSame(secondDiscriminator, appender.getDiscriminator(), "Second discriminator should overwrite the first one");
    }

    /**
     * Call {@code setDiscriminator(simpleDiscriminator)} twice in a row and
     * verify that the stored discriminator is still the original instance,
     * confirming idempotent behaviour.
     */
    @Test
    void setDiscriminator_idempotentBehavior() {
        // GIVEN
        SimpleDiscriminator<String> simpleDiscriminator = new SimpleDiscriminator<>("idempotent");
        // WHEN – set it the first time
        appender.setDiscriminator(simpleDiscriminator);
        // AND – set it a second time with the same instance
        appender.setDiscriminator(simpleDiscriminator);
        // THEN – the stored reference is unchanged
        assertSame(simpleDiscriminator, appender.getDiscriminator(), "Setting the same discriminator twice should leave the stored instance unchanged");
    }
}
