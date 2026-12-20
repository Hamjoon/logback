package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
// added import
// additional imports required for the test
// import ch.qos.logback.core.spi.AbstractLifeCycle;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setDiscriminator_Test {

    private TestSiftingAppender appender;

    @Mock
    private Discriminator<Object> mockDiscriminator;

    /**
     * Concrete subclass used only for testing the base class behaviour.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for the setDiscriminator test.
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // simple deterministic implementation.
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }
    }

    /**
     * Very small concrete {@link Discriminator} implementation used in several tests.
     */
//     private static class SimpleDiscriminator extends AbstractLifeCycle implements Discriminator<Object> {

        private final String key;

        SimpleDiscriminator(String key) {
            this.key = key;
        }

        /* The current Logback version used in this project defines the method name
         * {@code getKey()} (instead of {@code getDiscriminatingKey()}). */
        @Override
        public String getKey() {
            return key;
        }

        @Override
        public String getDiscriminatingValue(Object event) {
            return "value";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // The appender must be started before it can be used in a realistic scenario,
        // but for the simple setter/getter test it is not strictly necessary.
        // Still, invoking start() mirrors normal usage and ensures internal
        // structures (e.g., AppenderTracker) are initialised.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may have allocated.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Helper to create a fresh SimpleDiscriminator with a unique key.
     */
    private static SimpleDiscriminator newSimpleDiscriminator() {
        return new SimpleDiscriminator("key-" + System.nanoTime());
    }

    /**
     * Test data for the generic “setDiscriminator” group.
     */
    private static Stream<Arguments> setDiscriminatorProvider() {
        return Stream.of(// non‑null assignment
        Arguments.of(newSimpleDiscriminator(), (Consumer<Discriminator<Object>>) d -> {
        }), // null assignment
        Arguments.of(null, (Consumer<Discriminator<Object>>) d -> {
        }));
    }

    /**
     * Test data for “null then non‑null” scenario.
     */
    private static Stream<Arguments> nullThenNonNullProvider() {
        SimpleDiscriminator sd = newSimpleDiscriminator();
        return Stream.of(Arguments.of(sd));
    }

    /**
     * Test data for “non‑null then null” scenario.
     */
    private static Stream<Arguments> nonNullThenNullProvider() {
        SimpleDiscriminator sd = newSimpleDiscriminator();
        return Stream.of(Arguments.of(sd));
    }

    /**
     * Test data for “same instance repeatedly” scenario.
     */
    private static Stream<Arguments> sameInstanceRepeatedlyProvider() {
        SimpleDiscriminator shared = newSimpleDiscriminator();
        return Stream.of(Arguments.of(shared));
    }

    @Test
    void setDiscriminator_assignsDiscriminatorCorrectly() {
        // GIVEN – a mock Discriminator (provided by @Mock)
        // WHEN
        appender.setDiscriminator(mockDiscriminator);
        // THEN
        assertSame(mockDiscriminator, appender.getDiscriminator(), "The discriminator set via setDiscriminator should be returned by getDiscriminator");
    }

    @Test
    void setDiscriminator_allowsNullAssignment() {
        // GIVEN a previously set discriminator
        appender.setDiscriminator(mockDiscriminator);
        assertNotNull(appender.getDiscriminator());
        // WHEN a null discriminator is set
        appender.setDiscriminator(null);
        // THEN the internal field should now be null
        assertNull(appender.getDiscriminator(), "Setting a null discriminator should clear the previously stored discriminator");
    }

    @ParameterizedTest
    @MethodSource("setDiscriminatorProvider")
    void setDiscriminator_variousScenarios(Discriminator<Object> discriminator, java.util.function.Consumer<Discriminator<Object>> verifier) {
        // GIVEN – the appender is already started (handled by @BeforeEach)
        // WHEN – setDiscriminator is called with the supplied argument
        appender.setDiscriminator(discriminator);
        // THEN – basic verification that the getter reflects the set value
        if (discriminator == null) {
            assertNull(appender.getDiscriminator(), "Getter should return null after a null assignment");
        } else {
            assertSame(discriminator, appender.getDiscriminator(), "Getter should return the same discriminator that was set");
        }
        // Additional custom verification (no‑op in current provider)
        verifier.accept(discriminator);
    }

    @ParameterizedTest
    @MethodSource("nullThenNonNullProvider")
    void setDiscriminator_nullThenNonNull(SimpleDiscriminator later) {
        // GIVEN – first set to null
        appender.setDiscriminator(null);
        assertNull(appender.getDiscriminator(), "Initially should be null");
        // WHEN – set a real discriminator after the null
        appender.setDiscriminator(later);
        // THEN – getter returns the later (non‑null) instance
        assertSame(later, appender.getDiscriminator(), "After a null followed by a non‑null, getter should return the non‑null instance");
    }

    @ParameterizedTest
    @MethodSource("nonNullThenNullProvider")
    void setDiscriminator_nonNullThenNull(SimpleDiscriminator first) {
        // GIVEN – a non‑null discriminator is set
        appender.setDiscriminator(first);
        assertSame(first, appender.getDiscriminator());
        // WHEN – a null is set afterwards
        appender.setDiscriminator(null);
        // THEN – getter must return null
        assertNull(appender.getDiscriminator(), "A subsequent null assignment should clear the previously stored discriminator");
    }

    @ParameterizedTest
    @MethodSource("sameInstanceRepeatedlyProvider")
    void setDiscriminator_sameInstanceRepeatedly(SimpleDiscriminator shared) {
        // First assignment
        appender.setDiscriminator(shared);
        assertSame(shared, appender.getDiscriminator());
        // Second assignment with the *same* instance
        appender.setDiscriminator(shared);
        assertSame(shared, appender.getDiscriminator(), "Setting the same instance twice should leave the reference unchanged");
    }

    @Test
    void setDiscriminator_noSideEffectOnOtherFields() {
        // Capture the default values before any mutation.
        int defaultMax = AppenderTracker.DEFAULT_MAX_COMPONENTS;
        Duration defaultTimeout = new Duration(AppenderTracker.DEFAULT_TIMEOUT);
        // Sanity check that the appender starts with those defaults.
        assertEquals(defaultMax, appender.getMaxAppenderCount(), "Pre‑condition: maxAppenderCount should be the default");
        assertEquals(defaultTimeout, appender.getTimeout(), "Pre‑condition: timeout should be the default");
        // Perform the operation under test.
        SimpleDiscriminator sd = newSimpleDiscriminator();
        appender.setDiscriminator(sd);
        // Verify that unrelated fields remain unchanged.
        assertEquals(defaultMax, appender.getMaxAppenderCount(), "Setting a discriminator must not modify maxAppenderCount");
        assertEquals(defaultTimeout, appender.getTimeout(), "Setting a discriminator must not modify timeout");
    }

    @Test
    void setDiscriminator_withMockDiscriminator() {
        // GIVEN – a Mockito mock (injected via @Mock)
        // WHEN
        appender.setDiscriminator(mockDiscriminator);
        // THEN – the getter returns exactly the same mock instance
        assertSame(mockDiscriminator, appender.getDiscriminator(), "The mock discriminator should be stored unchanged");
        // Verify that no interaction with the mock occurs during the setter.
        verifyNoInteractions(mockDiscriminator);
    }
}