package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getSiftModel_Test {

    private TestSiftingAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link SiftingAppenderBase}
     * that provides no‑op implementations for the abstract methods.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for getSiftModel tests
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            // deterministic behaviour
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            // deterministic enough for tests
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        appender = new TestSiftingAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice)
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Supplies a stream of models (including {@code null}) for the parameterized test.
     */
    private static Stream<SiftModel> modelProvider() {
        return Stream.of(// explicit null assignment
        null, // a regular non‑null instance
        new SiftModel());
    }

    @Test
    void getSiftModel_returnsNullWhenNotSet() {
        // GIVEN – a freshly created appender (setUp already performed)
        // WHEN
        SiftModel result = appender.getSiftModel();
        // THEN
        assertNull(result, "SiftModel should be null before any explicit set");
    }

    @Test
    void getSiftModel_returnsModelThatWasSet() {
        // GIVEN
        // using a real instance; no internal state needed
        SiftModel expectedModel = new SiftModel();
        appender.setSiftModel(expectedModel);
        // WHEN
        SiftModel actualModel = appender.getSiftModel();
        // THEN
        assertSame(expectedModel, actualModel, "getSiftModel should return the exact instance that was set via setSiftModel");
    }

    /**
     * Parameterized test that verifies the getter works for both null and non‑null values.
     */
    @ParameterizedTest
    @MethodSource("modelProvider")
    void getSiftModel_behaviourWithVariousInputs(SiftModel modelToSet) {
        // GIVEN – set the model (which may be null)
        appender.setSiftModel(modelToSet);
        // WHEN
        SiftModel result = appender.getSiftModel();
        // THEN – the getter must return exactly what was set
        assertSame(modelToSet, result, () -> "Expected getSiftModel to return " + modelToSet + " after setSiftModel");
    }

    /**
     * Re‑setting the model should replace the previous one.
     */
    @Test
    void getSiftModel_returnsLatestModelAfterMultipleSets() {
        // GIVEN – first model
        SiftModel first = new SiftModel();
        appender.setSiftModel(first);
        assertSame(first, appender.getSiftModel(), "Initial set should be reflected");
        // AND – second model
        SiftModel second = new SiftModel();
        appender.setSiftModel(second);
        // WHEN
        SiftModel result = appender.getSiftModel();
        // THEN
        assertSame(second, result, "After a second setSiftModel call, getter must return the latest model");
        assertNotSame(first, result, "The previous model should no longer be returned");
    }
}