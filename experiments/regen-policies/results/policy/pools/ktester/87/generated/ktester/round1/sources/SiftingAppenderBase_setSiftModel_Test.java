package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setSiftModel_Test {

    private TestAppender appender;

    /**
     * Concrete implementation of the abstract SiftingAppenderBase used only for testing.
     */
    private static class TestAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // No‑op for the purpose of this test
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // arbitrary value – not used in these tests
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            // arbitrary implementation
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites
        appender = null;
    }

    private static Stream<Arguments> provideSetSiftModelScenarios() {
        // non‑mock concrete instance
        SiftModel instanceA = new SiftModel();
        SiftModel instanceB = new SiftModel();
        return Stream.of(// Assign null
        Arguments.of("Assign null to the sift model; getter should return null", // first (no prior model)
        null, // second (the value being set)
        null, // expected result
        null), // Set the same instance twice
        Arguments.of("Set the same SiftModel instance twice; getter should still return the original instance", // first
        instanceA, // second (same reference)
        instanceA, // expected
        instanceA), // Replace with a different instance
        Arguments.of("Replace an existing SiftModel with a different instance; getter should return the new instance", // first
        instanceA, // second (different reference)
        instanceB, // expected
        instanceB));
    }

    @Test
    void setSiftModel_assignsModel() {
        // GIVEN
        SiftModel mockModel = mock(SiftModel.class);
        assertNull(appender.getSiftModel(), "Initially the sift model should be null");
        // WHEN
        appender.setSiftModel(mockModel);
        // THEN
        assertSame(mockModel, appender.getSiftModel(), "The model returned by getSiftModel() must be the same instance passed to setSiftModel()");
    }

    @Test
    void setSiftModel_overwritesPreviousModel() {
        // GIVEN
        SiftModel firstModel = mock(SiftModel.class);
        SiftModel secondModel = mock(SiftModel.class);
        appender.setSiftModel(firstModel);
        assertSame(firstModel, appender.getSiftModel(), "First model should be stored correctly");
        // WHEN
        appender.setSiftModel(secondModel);
        // THEN
        assertSame(secondModel, appender.getSiftModel(), "Calling setSiftModel a second time must replace the previous model");
    }

    /**
     * Parameterized test that covers the remaining scenarios described in the JSON test cases:
     *   1. Assigning {@code null} as the model.
     *   2. Setting the same instance twice (no change expected).
     *   3. Replacing an existing model with a different instance.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSetSiftModelScenarios")
    void setSiftModel_variousScenarios(String description, SiftModel first, SiftModel second, SiftModel expected) {
        // GIVEN – optionally set a first model if it is not null
        if (first != null) {
            appender.setSiftModel(first);
            assertSame(first, appender.getSiftModel(), "Pre‑condition: first model should be stored correctly");
        } else {
            assertNull(appender.getSiftModel(), "Pre‑condition: model should be null before first set");
        }
        // WHEN – set the second model (could be null, same instance, or a different one)
        appender.setSiftModel(second);
        // THEN – the getter must return the expected reference
        assertSame(expected, appender.getSiftModel(), "After setSiftModel, getSiftModel() should return the expected reference");
    }
}
