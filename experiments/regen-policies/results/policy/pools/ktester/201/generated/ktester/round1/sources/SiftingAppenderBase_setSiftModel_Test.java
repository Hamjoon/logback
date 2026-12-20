package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setSiftModel_Test {

    /**
     * A concrete instance of the abstract class under test.
     */
    private SiftingAppenderBase<String> appender;

    /**
     * Mocked {@link SiftModel} used as a test double.
     */
    @Mock
    private SiftModel mockSiftModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of SiftingAppenderBase.
        appender = new SiftingAppenderBase<String>() {

            @Override
            protected void append(String event) {
                // No‑op: not needed for the setSiftModel test.
            }

            @Override
            protected boolean eventMarksEndOfLife(String event) {
                // Return false to keep the appender alive during the test.
                return false;
            }

            @Override
            protected long getTimestamp(String event) {
                // Return a deterministic timestamp.
                return System.currentTimeMillis();
            }
        };
        // The appender does not need to be started for the
        // setSiftModel / getSiftModel tests, and starting it would
        // trigger a NPE because the discriminator is not configured.
        // Hence we deliberately omit appender.start().
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that no background threads linger.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void setSiftModel_assignsModelCorrectly() {
        // GIVEN – a mock SiftModel (already injected by Mockito)
        assertNotNull(mockSiftModel, "Mock SiftModel should have been created");
        // WHEN – the model is set on the appender
        appender.setSiftModel(mockSiftModel);
        // THEN – the getter returns the same instance
        SiftModel retrieved = appender.getSiftModel();
        assertSame(mockSiftModel, retrieved, "The SiftModel returned by getSiftModel should be the one set via setSiftModel");
    }

    @Test
    void setSiftModel_allowsNullValue() {
        // GIVEN – the appender currently holds a non‑null model
        appender.setSiftModel(mockSiftModel);
        assertNotNull(appender.getSiftModel(), "Pre‑condition: model should be non‑null");
        // WHEN – the model is cleared by passing null
        appender.setSiftModel(null);
        // THEN – the getter reflects the null assignment
        assertNull(appender.getSiftModel(), "After setting null, getSiftModel should return null");
    }

    /**
     * Update scenario – repeated invocations replace the previously stored model.
     * This test mirrors the "setSiftModel update (multiple calls)" group from the
     * supplied JSON test cases.
     */
    @Test
    void setSiftModel_multipleCalls_replacesPreviousModel() {
        // GIVEN – two distinct SiftModel instances (using the no‑arg constructor)
        SiftModel firstModel = new SiftModel();
        SiftModel secondModel = new SiftModel();
        // WHEN – set the first model, then replace it with the second
        appender.setSiftModel(firstModel);
        appender.setSiftModel(secondModel);
        // THEN – the getter returns the second model, not the first
        SiftModel retrieved = appender.getSiftModel();
        assertSame(secondModel, retrieved, "After the second call, getSiftModel should return the second SiftModel instance");
        assertNotSame(firstModel, retrieved, "The first SiftModel instance should have been replaced");
    }
}
