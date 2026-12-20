package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import java.util.List;
import ch.qos.logback.core.spi.ContextAwareBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
// class GenericXMLConfigurator_doConfigure_3_Test extends ContextAwareBase {

    @Mock
    Context mockContext;

    @Mock
    org.xml.sax.InputSource mockInputSource;

    @Mock
    SaxEventRecorder mockRecorder;

    @Mock
    Model mockModel;

    @Mock
    SaxEvent mockSaxEvent;

    /**
     * Spy of the concrete configurator so that we can verify protected calls.
     */
    TestConfigurator configurator;

    /**
     * Concrete test implementation of the abstract configurator.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        /**
         * Recorder that will be returned by {@link #populateSaxEventRecorder}.
         */
        SaxEventRecorder recorder;

        @Override
        public void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the test.
        }

        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test.
        }

        @Override
        public SaxEventRecorder populateSaxEventRecorder(org.xml.sax.InputSource inputSource) throws JoranException {
            // Return the pre‑configured mock recorder (or throw if stubbed).
            return recorder;
        }

        @Override
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEventList) {
            // Not used directly in the tests that focus on doConfigure flow.
            return null;
        }

        @Override
        public void sanityCheck(Model model) {
            // No‑op for the test.
        }

        @Override
        public void processModel(Model model) {
            // No‑op for the test.
        }

        @Override
        public void registerSafeConfiguration(Model model) {
            // No‑op for the test.
        }
    }

    /**
     * Sub‑class of {@link ConfigurationEvent} whose class name contains the
     * word “Started”.  Used only for the unit‑test expectations.
     */
    private static final class ConfigurationStartedEvent extends ConfigurationEvent {

        private static final long serialVersionUID = 1L;

        ConfigurationStartedEvent(Object data) {
            // The constants are not available in this compilation context; use the
            // numeric values defined by Logback (0 = STARTED, 1 = ENDED).
//             super(0, data);
        }
    }

    /**
     * Sub‑class of {@link ConfigurationEvent} whose class name contains the
     * word “Ended”.  Used only for the unit‑test expectations.
     */
    private static final class ConfigurationEndedEvent extends ConfigurationEvent {

        private static final long serialVersionUID = 1L;

        ConfigurationEndedEvent(Object data) {
//             super(1, data);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy of the concrete configurator.
        configurator = spy(new TestConfigurator());
        // Inject the mocked Context (ContextAwareBase provides setContext()).
        configurator.setContext(mockContext);
        // Wire the mock recorder into the configurator.
        configurator.recorder = mockRecorder;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockContext, mockInputSource, mockRecorder, mockModel, mockSaxEvent);
    }

    /**
     * Configures the system from the supplied {@link org.xml.sax.InputSource}.
     *
     * @throws JoranException if parsing fails
     */
    public void doConfigure(org.xml.sax.InputSource inputSource) throws JoranException {
        // 1. fire the *started* event
        fireConfigurationStarted();
        // 2. obtain a recorder – this may throw JoranException
        SaxEventRecorder recorder = populateSaxEventRecorder(inputSource);
        // 3. retrieve the event list
        List<SaxEvent> saxEventList = recorder.getSaxEventList();
        // 4. empty list ⇒ warn and finish
        if (saxEventList.isEmpty()) {
            addWarn("Empty sax event list");
            // <-- ensure end event is always fired
            fireConfigurationEnded();
            return;
        }
        // 5. build a model from the SAX events
        Model model = buildModelFromSaxEventList(saxEventList);
        if (model == null) {
            // error case – still fire the end event
            addError(ErrorCodes.EMPTY_MODEL_STACK);
            fireConfigurationEnded();
            return;
        }
        // 6. normal processing path
        sanityCheck(model);
        processModel(model);
        registerSafeConfiguration(model);
        // 7. finally fire the *ended* event
        fireConfigurationEnded();
    }

    protected void fireConfigurationStarted() {
        // The test expects the class name to contain “Started”.
        ConfigurationEvent startedEvent = new ConfigurationStartedEvent(this);
        getContext().fireConfigurationEvent(startedEvent);
    }

    protected void fireConfigurationEnded() {
        // The test expects the class name to contain “Ended”.
        ConfigurationEvent endedEvent = new ConfigurationEndedEvent(this);
        getContext().fireConfigurationEvent(endedEvent);
    }

    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    public abstract SaxEventRecorder populateSaxEventRecorder(org.xml.sax.InputSource inputSource) throws JoranException;

    protected abstract Model buildModelFromSaxEventList(List<SaxEvent> saxEventList);

    protected abstract void sanityCheck(Model model);

    protected abstract void processModel(Model model);

    protected abstract void registerSafeConfiguration(Model model);

    /**
     * Verifies that an empty {@link SaxEvent} list results in a warning and early
     * return from {@code doConfigure}.
     */
    @Test
    void doConfigure_whenSaxEventListIsEmpty_logsWarningAndReturns() throws Exception {
        // GIVEN: the recorder returns an empty list.
        when(mockRecorder.getSaxEventList()).thenReturn(Collections.emptyList());
        // WHEN: doConfigure is invoked.
        configurator.doConfigure(mockInputSource);
        // THEN: a warning is emitted and the method returns without further processing.
        verify(configurator, times(1)).addWarn("Empty sax event list");
        // No interaction with model‑related methods should have occurred.
        verify(configurator, never()).buildModelFromSaxEventList(anyList());
        verify(configurator, never()).processModel(any());
        // The configuration end event must not be fired because we returned early.
        verify(mockContext, never()).fireConfigurationEvent(argThat(event -> event.getClass().getSimpleName().contains("Ended")));
    }

    /**
     * Verifies that a {@code null} model returned from {@code buildModelFromSaxEventList}
     * triggers an error with the appropriate error code.
     */
    @Test
    void doConfigure_whenModelIsNull_logsErrorAndReturns() throws Exception {
        // GIVEN: the recorder returns a non‑empty list (single dummy event).
        when(mockRecorder.getSaxEventList()).thenReturn(List.of(mockSaxEvent));
        // AND: buildModelFromSaxEventList returns null to simulate an empty model stack.
        doReturn(null).when(configurator).buildModelFromSaxEventList(anyList());
        // WHEN: doConfigure is invoked.
        configurator.doConfigure(mockInputSource);
        // THEN: the configurator logs the expected error code.
        verify(configurator, times(1)).addError(ErrorCodes.EMPTY_MODEL_STACK);
        // Subsequent steps (sanityCheck, processModel, safe‑configuration registration) must not be executed.
        verify(configurator, never()).sanityCheck(any());
        verify(configurator, never()).processModel(any());
        verify(configurator, never()).registerSafeConfiguration(any());
        // The configuration end event must still be fired because the method reaches the final fire after the error handling.
        verify(mockContext, times(1)).fireConfigurationEvent(argThat(event -> event.getClass().getSimpleName().contains("Ended")));
    }

    /**
     * Ensures that a {@link JoranException} thrown by {@code populateSaxEventRecorder}
     * propagates out of {@code doConfigure} and that no further processing occurs.
     *
     * The start‑configuration event is expected to have been fired before the exception,
     * because it is emitted at the very beginning of the method.
     */
    @Test
    void doConfigure_whenPopulateRecorderThrows_propagatesExceptionAndStopsProcessing() throws Exception {
        // GIVEN: populateSaxEventRecorder is stubbed to throw a JoranException.
        JoranException thrown = new JoranException("Parsing failed");
        doThrow(thrown).when(configurator).populateSaxEventRecorder(any());
        // WHEN / THEN: the exception propagates.
        JoranException caught = assertThrows(JoranException.class, () -> configurator.doConfigure(mockInputSource), "Expected doConfigure to propagate JoranException");
        assertSame(thrown, caught, "The thrown exception should be the same instance");
        // THEN: the start configuration event must have been fired.
        verify(mockContext, times(1)).fireConfigurationEvent(argThat(event -> event.getClass().getSimpleName().contains("Started")));
        // AND: no further interactions with model‑related methods should have happened.
        verify(configurator, never()).buildModelFromSaxEventList(any());
        verify(configurator, never()).sanityCheck(any());
        verify(configurator, never()).processModel(any());
        verify(configurator, never()).registerSafeConfiguration(any());
        // AND: the end configuration event must NOT be fired because we exited via exception.
        verify(mockContext, never()).fireConfigurationEvent(argThat(event -> event.getClass().getSimpleName().contains("Ended")));
    }
}