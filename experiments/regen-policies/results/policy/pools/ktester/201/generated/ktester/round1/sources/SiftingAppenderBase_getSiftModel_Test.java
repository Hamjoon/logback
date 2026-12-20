package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getSiftModel_Test {

    private TestSiftingAppender appender;

    @Mock
    private SiftModel mockSiftModel;

    @Mock
    private Discriminator<Object> mockDiscriminator;

    /**
     * Concrete implementation of the abstract {@code SiftingAppenderBase}
     * for testing purposes.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for getter tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test to avoid state leakage.
        appender = new TestSiftingAppender();
        // Configure a mock discriminator so that start() does not throw NPE.
        when(mockDiscriminator.isStarted()).thenReturn(true);
        appender.setDiscriminator(mockDiscriminator);
        // Starting the appender mirrors realistic usage and ensures internal state is initialized.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources (if any were allocated).
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getSiftModel_ShouldReturnNull_WhenNotSet() {
        // When
        SiftModel result = appender.getSiftModel();
        // Then
        assertNull(result, "Expected getSiftModel() to return null when no model has been set");
    }

    @Test
    void getSiftModel_ShouldReturnPreviouslySetModel() {
        // Given
        appender.setSiftModel(mockSiftModel);
        // When
        SiftModel result = appender.getSiftModel();
        // Then
        assertSame(mockSiftModel, result, "getSiftModel() should return the exact instance that was set via setSiftModel()");
    }
}
