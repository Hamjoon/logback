package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class AbstractDiscriminator_isStarted_Test {

    private TestDiscriminator discriminator;

    private LifecycleDiscriminator lifecycleDiscriminator;

    private NoOpLifecycleDiscriminator noOpDiscriminator;

    /**
     * Minimal concrete subclass used only for testing the protected {@code started} flag.
     */
    private static class TestDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public void start() {
            // no‑op for this test
        }

        @Override
        public void stop() {
            // no‑op for this test
        }

        /**
         * Required abstract method from {@link AbstractDiscriminator}.
         * The implementation is irrelevant for these tests, so we simply return {@code null}.
         */
        @Override
        public String getDiscriminatingValue(String event) {
            return null;
        }

        /**
         * Required abstract method from {@link Discriminator}.
         * The implementation is irrelevant for these tests, so we simply return a constant.
         */
        @Override
        public String getKey() {
            return "testKey";
        }

        /**
         * Allows the test to change the protected {@code started} field.
         */
        void setStarted(boolean started) {
            this.started = started;
        }
    }

    /**
     * Concrete subclass that correctly updates the {@code started} flag.
     */
    private static class LifecycleDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public void start() {
            // typical implementation: mark as started
            this.started = true;
        }

        @Override
        public void stop() {
            // typical implementation: mark as stopped
            this.started = false;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            return null;
        }

        @Override
        public String getKey() {
            return "lifecycleKey";
        }

        /**
         * Test‑only helper to set the flag directly.
         */
        void setStarted(boolean started) {
            this.started = started;
        }
    }

    /**
     * Concrete subclass that overrides lifecycle methods but does NOT change the flag.
     */
    private static class NoOpLifecycleDiscriminator extends AbstractDiscriminator<String> {

        @Override
        public void start() {
            // intentionally empty – does not touch {@code started}
        }

        @Override
        public void stop() {
            // intentionally empty – does not touch {@code started}
        }

        @Override
        public String getDiscriminatingValue(String event) {
            return null;
        }

        @Override
        public String getKey() {
            return "noopKey";
        }

        /**
         * Test‑only helper to set the flag directly.
         */
        void setStarted(boolean started) {
            this.started = started;
        }
    }

    private static class ReflectionCase {

        final boolean value;

        final String description;

        ReflectionCase(boolean value, String description) {
            this.value = value;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid state leakage.
        discriminator = new TestDiscriminator();
        lifecycleDiscriminator = new LifecycleDiscriminator();
        noOpDiscriminator = new NoOpLifecycleDiscriminator();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain.
        discriminator = null;
        lifecycleDiscriminator = null;
        noOpDiscriminator = null;
    }

    private static Stream<ReflectionCase> reflectionCases() {
        return Stream.of(new ReflectionCase(true, "Using reflection to set the protected 'started' field to true should make isStarted() return true."), new ReflectionCase(false, "Using reflection to set the protected 'started' field to false should make isStarted() return false."));
    }

    @Test
    @DisplayName("isStarted() should return false by default")
    void shouldReturnFalseWhenNotStarted() {
        // given – a newly created discriminator (started flag defaults to false)
        // when
        boolean result = discriminator.isStarted();
        // then
        assertFalse(result, "Newly created discriminator must report not started");
    }

    @Test
    @DisplayName("isStarted() should reflect the value set via setStarted(true)")
    void shouldReturnTrueWhenStartedFlagIsTrue() {
        // given
        discriminator.setStarted(true);
        // when
        boolean result = discriminator.isStarted();
        // then
        assertTrue(result, "Discriminator should report started after flag is set to true");
    }

    @Test
    @DisplayName("isStarted() should reflect the value set via setStarted(false) after being true")
    void shouldReturnFalseWhenStartedFlagIsReset() {
        // given
        discriminator.setStarted(true);
        assertTrue(discriminator.isStarted(), "Pre‑condition check: flag should be true");
        discriminator.setStarted(false);
        // when
        boolean result = discriminator.isStarted();
        // then
        assertFalse(result, "Discriminator should report not started after flag is reset to false");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("reflectionCases")
    @DisplayName("isStarted() after setting 'started' via reflection")
    void shouldReflectReflectionManipulation(ReflectionCase rc) throws Exception {
        // given – use reflection to set the protected field
        Field startedField = AbstractDiscriminator.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(lifecycleDiscriminator, rc.value);
        // when
        boolean result = lifecycleDiscriminator.isStarted();
        // then
        assertEquals(rc.value, result, rc.description);
    }

    @Test
    @DisplayName("isStarted() returns true after calling start()")
    void shouldBeStartedAfterStart() {
        lifecycleDiscriminator.start();
        assertTrue(lifecycleDiscriminator.isStarted(), "Calling start() should set started flag to true");
    }

    @Test
    @DisplayName("isStarted() returns false after start() then stop()")
    void shouldBeStoppedAfterStop() {
        lifecycleDiscriminator.start();
        assertTrue(lifecycleDiscriminator.isStarted(), "Pre‑condition: after start() the flag must be true");
        lifecycleDiscriminator.stop();
        assertFalse(lifecycleDiscriminator.isStarted(), "Calling stop() should reset started flag to false");
    }

    @Test
    @DisplayName("start/stop cycle: start → true, stop → false, start → true")
    void shouldHandleStartStopCycle() {
        // first start
        lifecycleDiscriminator.start();
        assertTrue(lifecycleDiscriminator.isStarted(), "First start() must set flag to true");
        // then stop
        lifecycleDiscriminator.stop();
        assertFalse(lifecycleDiscriminator.isStarted(), "First stop() must reset flag to false");
        // start again
        lifecycleDiscriminator.start();
        assertTrue(lifecycleDiscriminator.isStarted(), "Second start() must set flag back to true");
    }

    @Test
    @DisplayName("Overridden start() without flag change leaves isStarted() false")
    void noOpStartShouldNotChangeFlag() {
        // flag is false by default
        assertFalse(noOpDiscriminator.isStarted(), "Pre‑condition: newly created discriminator reports not started");
        // overridden but no flag change
        noOpDiscriminator.start();
        assertFalse(noOpDiscriminator.isStarted(), "Overridden start() that does not modify the flag must leave isStarted() false");
    }

    @Test
    @DisplayName("Overridden stop() without flag change leaves isStarted() unchanged")
    void noOpStopShouldNotChangeFlag() {
        // manually set flag to true to see that stop() does not affect it
        noOpDiscriminator.setStarted(true);
        assertTrue(noOpDiscriminator.isStarted(), "Pre‑condition: flag manually set to true");
        // overridden but no flag change
        noOpDiscriminator.stop();
        assertTrue(noOpDiscriminator.isStarted(), "Overridden stop() that does not modify the flag must leave isStarted() unchanged");
    }
}
