package ch.qos.logback.core.sift;

import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getSiftModel_Test {

    private TestSiftingAppender appender;

    @Mock
    private SiftModel mockSiftModel;

    @Mock
    private SiftModel // for re‑setting tests
    secondMockSiftModel;

    @Mock
    private SiftModel // for multiple‑set tests
    thirdMockSiftModel;

    /**
     * Minimal concrete implementation of the abstract {@link SiftingAppenderBase}.
     * The {@code start()} and {@code stop()} methods are overridden to avoid the
     * {@link Discriminator} null‑pointer issue that would otherwise arise in the
     * base implementation.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<Object> {

        @Override
        protected void append(Object event) {
            // No‑op – not needed for getter/setter tests
        }

        @Override
        protected boolean eventMarksEndOfLife(Object event) {
            return false;
        }

        @Override
        protected long getTimestamp(Object event) {
            return System.currentTimeMillis();
        }

        /**
         * Bypass the original start logic that expects a non‑null discriminator.
         */
        @Override
        public void start() {
            // Directly mark the appender as started without delegating to the
            // superclass implementation that would try to use a null discriminator.
            this.started = true;
        }

        /**
         * Bypass the original stop logic for the same reason.
         */
        @Override
        public void stop() {
            this.started = false;
        }
    }

    /**
     * Simple concrete subclass of {@link SiftModel} used for polymorphic tests.
     */
    private static class CustomSiftModel extends SiftModel {
        // No additional behaviour required for the test
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // The appender does not need to be started for the getter/setter tests.
    }

    @Test
    void getSiftModel_returnsNullWhenNotSet() {
        // given – nothing is set
        // when
        SiftModel result = appender.getSiftModel();
        // then
        assertNull(result, "SiftModel should be null before any setter call");
    }

    @Test
    void getSiftModel_returnsSetModel() {
        // given
        appender.setSiftModel(mockSiftModel);
        // when
        SiftModel result = appender.getSiftModel();
        // then
        assertSame(mockSiftModel, result, "SiftModel returned by getSiftModel() should be the same instance set via setSiftModel()");
    }

    @Test
    void getSiftModel_returnsNullWhenExplicitlySetToNull() {
        // given
        appender.setSiftModel(null);
        // when
        SiftModel result = appender.getSiftModel();
        // then
        assertNull(result, "Explicitly setting a null SiftModel must be reflected by the getter");
    }

    @Test
    void getSiftModel_overwritesPreviousInstance() {
        // given – first set
        appender.setSiftModel(mockSiftModel);
        // when – second set
        appender.setSiftModel(secondMockSiftModel);
        // then
        SiftModel result = appender.getSiftModel();
        assertSame(secondMockSiftModel, result, "The second call to setSiftModel should overwrite the previous reference");
    }

    @Test
    void getSiftModel_isUnchangedByLifecycleStartStop() {
        // given
        appender.setSiftModel(mockSiftModel);
        // when – invoke lifecycle methods (our overridden start/stop do not touch the discriminator)
        appender.start();
        appender.stop();
        // then
        SiftModel result = appender.getSiftModel();
        assertSame(mockSiftModel, result, "Lifecycle start/stop must not modify the stored SiftModel reference");
    }

    @Test
    void getSiftModel_acceptsSubclassInstance() {
        // given – a concrete subclass of SiftModel
        CustomSiftModel customModel = new CustomSiftModel();
        appender.setSiftModel(customModel);
        // when
        SiftModel result = appender.getSiftModel();
        // then
        assertSame(customModel, result, "Getter must return the exact subclass instance that was set");
        assertTrue(result instanceof CustomSiftModel, "Returned instance should be recognised as a CustomSiftModel");
    }

    @Test
    void getSiftModel_returnsMockitoSpyUnmodified() {
        // given – a spy of a concrete SiftModel (using the subclass to guarantee a concrete class)
        CustomSiftModel realModel = new CustomSiftModel();
        CustomSiftModel spyModel = Mockito.spy(realModel);
        appender.setSiftModel(spyModel);
        // when
        SiftModel result = appender.getSiftModel();
        // then
        assertSame(spyModel, result, "Getter must return the spy instance without unwrapping or replacing it");
        // No verification of toString() – Mockito forbids that.
    }

    @Test
    void getSiftModel_returnsLastOfMultipleConsecutiveSets() {
        // given – three successive set calls
        appender.setSiftModel(mockSiftModel);
        appender.setSiftModel(secondMockSiftModel);
        appender.setSiftModel(thirdMockSiftModel);
        // when
        SiftModel result = appender.getSiftModel();
        // then
        assertSame(thirdMockSiftModel, result, "After multiple setSiftModel calls, the getter must return the most recent instance");
    }
}
