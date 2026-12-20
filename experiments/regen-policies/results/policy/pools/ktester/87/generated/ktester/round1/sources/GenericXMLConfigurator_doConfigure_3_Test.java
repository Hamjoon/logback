package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusUtil;
import static ch.qos.logback.core.spi.ConfigurationEvent.*;
import static org.mockito.ArgumentMatchers.*;
import org.xml.sax.InputSource;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added import
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_3_Test {

    @Mock
    Context mockContext;

    @Mock
    InputSource mockInputSource;

    /**
     * spy so that we can stub protected methods while still exercising the real doConfigure
     */
    @InjectMocks
    TestConfigurator configuratorSpy;

    /**
     * Concrete subclass that does nothing for the two abstract methods.
     * This enables us to focus on the {@code doConfigure} flow.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // inject the mocked Context into the configurator (ContextAwareBase provides setContext)
        configuratorSpy.setContext(mockContext);
    }

    @Test
    void doConfigure_whenSaxEventListIsEmpty_shouldWarnAndReturn() throws JoranException {
        // Arrange
        SaxEventRecorder emptyRecorder = mock(SaxEventRecorder.class);
        when(emptyRecorder.getSaxEventList()).thenReturn(Collections.emptyList());
        doReturn(emptyRecorder).when(configuratorSpy).populateSaxEventRecorder(any());
        // Act
        configuratorSpy.doConfigure(mockInputSource);
        // Assert
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        // start event must be the first interaction
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        // then the warning
        inOrder.verify(configuratorSpy).addWarn("Empty sax event list");
        // no further processing
        verify(configuratorSpy, never()).buildModelFromSaxEventList(anyList());
        verify(configuratorSpy, never()).processModel(any());
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }

    @Test
    void doConfigure_whenModelIsNull_shouldErrorAndReturn() throws JoranException {
        // Arrange
        SaxEvent dummyEvent = mock(SaxEvent.class);
        List<SaxEvent> nonEmptyEvents = Arrays.asList(dummyEvent);
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(nonEmptyEvents);
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        // force the model builder to return null
        doReturn(null).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        // Act
        configuratorSpy.doConfigure(mockInputSource);
        // Assert
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        inOrder.verify(configuratorSpy).addError(ErrorCodes.EMPTY_MODEL_STACK);
        verify(configuratorSpy, never()).sanityCheck(any());
        verify(configuratorSpy, never()).processModel(any());
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }

    @Test
    void doConfigure_successfulConfiguration_registersSafeConfigAndFiresSuccessEvent() throws Exception {
        // Arrange
        SaxEvent dummyEvent = mock(SaxEvent.class);
        List<SaxEvent> events = Arrays.asList(dummyEvent);
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(events);
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        Model mockModel = mock(Model.class);
        doReturn(mockModel).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        // sanityCheck and processModel are no‑ops (default behaviour)
        // Mock construction of StatusUtil to control the parsing‑error check
        try (MockedConstruction<StatusUtil> mockedStatusUtil = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(true))) {
            // Act
            configuratorSpy.doConfigure(mockInputSource);
        }
        // Assert
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        // 1. start event
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        // 2. info about safe fallback
        inOrder.verify(configuratorSpy).addInfo("Registering current configuration as safe fallback point");
        // 3. safe configuration registration
        inOrder.verify(configuratorSpy).registerSafeConfiguration(mockModel);
        // 4. successful end event
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("EndedSuccessfully")));
        // No error or warning logs
        verify(configuratorSpy, never()).addWarn(anyString());
        verify(configuratorSpy, never()).addError(anyString());
        // removed earlier error, keep for completeness
        verify(configuratorSpy, never()).addError(anyString());
    }

    @Test
    void doConfigure_whenXmlParsingErrors_fireFailureEventWithoutSafeRegistration() throws Exception {
        // Arrange
        SaxEvent dummyEvent = mock(SaxEvent.class);
        List<SaxEvent> events = Arrays.asList(dummyEvent);
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(events);
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        Model mockModel = mock(Model.class);
        doReturn(mockModel).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        // Mock StatusUtil to report parsing errors
        try (MockedConstruction<StatusUtil> mockedStatusUtil = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(false))) {
            // Act
            configuratorSpy.doConfigure(mockInputSource);
        }
        // Assert
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        // No safe‑fallback info
        verify(configuratorSpy, never()).addInfo("Registering current configuration as safe fallback point");
        // No registration
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        // Failure end event
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("EndedWithXMLParsingErrors")));
    }

    @Test
    void doConfigure_whenPopulateRecorderThrowsException_propagatesAndFiresStartEvent() throws Exception {
        // Arrange
        JoranException je = new JoranException("recorder failure");
        doThrow(je).when(configuratorSpy).populateSaxEventRecorder(any());
        // Act & Assert
        JoranException thrown = assertThrows(JoranException.class, () -> configuratorSpy.doConfigure(mockInputSource));
        assertSame(je, thrown);
        // start event must have been fired before the exception bubbled up
        verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        // nothing else should happen
        verify(configuratorSpy, never()).buildModelFromSaxEventList(any());
        verify(configuratorSpy, never()).sanityCheck(any());
        verify(configuratorSpy, never()).processModel(any());
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }

    @Test
    void doConfigure_whenBuildModelThrowsException_propagatesAndFiresStartEvent() throws Exception {
        // Arrange
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(Arrays.asList(mock(SaxEvent.class)));
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        JoranException je = new JoranException("model build failure");
        doThrow(je).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        // Act & Assert
        JoranException thrown = assertThrows(JoranException.class, () -> configuratorSpy.doConfigure(mockInputSource));
        assertSame(je, thrown);
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        // sanityCheck, processModel, etc. are never reached
        verify(configuratorSpy, never()).sanityCheck(any());
        verify(configuratorSpy, never()).processModel(any());
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }

    @Test
    void doConfigure_whenSanityCheckThrowsException_propagatesAndFiresStartEvent() throws Exception {
        // Arrange
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(Arrays.asList(mock(SaxEvent.class)));
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        Model mockModel = mock(Model.class);
        doReturn(mockModel).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        JoranException je = new JoranException("sanity failure");
        doThrow(je).when(configuratorSpy).sanityCheck(any());
        // Act & Assert
        JoranException thrown = assertThrows(JoranException.class, () -> configuratorSpy.doConfigure(mockInputSource));
        assertSame(je, thrown);
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        verify(configuratorSpy, never()).processModel(any());
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }

    @Test
    void doConfigure_whenProcessModelThrowsException_propagatesAndFiresStartEvent() throws Exception {
        // Arrange
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(Arrays.asList(mock(SaxEvent.class)));
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        Model mockModel = mock(Model.class);
        doReturn(mockModel).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        JoranException je = new JoranException("process failure");
        doThrow(je).when(configuratorSpy).processModel(any());
        // Act & Assert
        JoranException thrown = assertThrows(JoranException.class, () -> configuratorSpy.doConfigure(mockInputSource));
        assertSame(je, thrown);
        InOrder inOrder = inOrder(mockContext, configuratorSpy);
        inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }

    @Test
    void doConfigure_whenRegisterSafeConfigurationThrowsException_propagatesAndDoesNotFireSuccessEvent() throws Exception {
        // Arrange
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        when(recorder.getSaxEventList()).thenReturn(Arrays.asList(mock(SaxEvent.class)));
        doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
        Model mockModel = mock(Model.class);
        doReturn(mockModel).when(configuratorSpy).buildModelFromSaxEventList(anyList());
        // mock StatusUtil to report no parsing errors
        try (MockedConstruction<StatusUtil> mockedStatusUtil = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(true))) {
            // make registerSafeConfiguration throw
            doThrow(new IllegalStateException("safe registration failed")).when(configuratorSpy).registerSafeConfiguration(any());
            // Act & Assert
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configuratorSpy.doConfigure(mockInputSource));
            assertEquals("safe registration failed", thrown.getMessage());
            InOrder inOrder = inOrder(mockContext, configuratorSpy);
            inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
            inOrder.verify(configuratorSpy).addInfo("Registering current configuration as safe fallback point");
            // registration throws, so successful end event never occurs
            verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("EndedSuccessfully")));
        }
    }

//     @Test
//     void doConfigure_startEventAlwaysFiredFirst_forVariousEarlyExits() throws Exception {
//         // Helper to verify start event order
//         Answer<Void> verifyStartFirst = invocation -> {
//             InOrder inOrder = inOrder(mockContext, configuratorSpy);
//             inOrder.verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
//             return null;
//         };
//         // a) empty sax list
//         {
//             SaxEventRecorder emptyRecorder = mock(SaxEventRecorder.class);
//             when(emptyRecorder.getSaxEventList()).thenReturn(Collections.emptyList());
//             doReturn(emptyRecorder).when(configuratorSpy).populateSaxEventRecorder(any());
//             configuratorSpy.doConfigure(mockInputSource);
//             verifyStartFirst.answer(null);
//         }
//         // b) null model
//         {
//             SaxEventRecorder recorder = mock(SaxEventRecorder.class);
//             when(recorder.getSaxEventList()).thenReturn(Arrays.asList(mock(SaxEvent.class)));
//             doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
//             doReturn(null).when(configuratorSpy).buildModelFromSaxEventList(anyList());
//             configuratorSpy.doConfigure(mockInputSource);
//             verifyStartFirst.answer(null);
//         }
//         // c) parsing errors path
//         {
//             SaxEventRecorder recorder = mock(SaxEventRecorder.class);
//             when(recorder.getSaxEventList()).thenReturn(Arrays.asList(mock(SaxEvent.class)));
//             doReturn(recorder).when(configuratorSpy).populateSaxEventRecorder(any());
//             Model mockModel = mock(Model.class);
//             doReturn(mockModel).when(configuratorSpy).buildModelFromSaxEventList(anyList());
//             try (MockedConstruction<StatusUtil> mockedStatusUtil = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(false))) {
//                 configuratorSpy.doConfigure(mockInputSource);
//                 verifyStartFirst.answer(null);
//             }
//         }
//     }

    @Test
    void doConfigure_whenInputSourceIsNull_propagatesExceptionAndFiresStartEvent() throws Exception {
        // Arrange: make populateSaxEventRecorder throw because of null argument
        JoranException je = new JoranException("null input source");
        doThrow(je).when(configuratorSpy).populateSaxEventRecorder(isNull());
        // Act & Assert
        JoranException thrown = // cast null to InputSource to avoid ambiguous overload
        assertThrows(// cast null to InputSource to avoid ambiguous overload
        JoranException.class, () -> configuratorSpy.doConfigure((InputSource) null));
        assertSame(je, thrown);
        // start event must still be fired
        verify(mockContext).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Started")));
        // nothing else should happen
        verify(configuratorSpy, never()).buildModelFromSaxEventList(any());
        verify(configuratorSpy, never()).sanityCheck(any());
        verify(configuratorSpy, never()).processModel(any());
        verify(configuratorSpy, never()).registerSafeConfiguration(any());
        verify(mockContext, never()).fireConfigurationEvent(argThat(e -> e.getClass().getSimpleName().contains("Ended")));
    }
}