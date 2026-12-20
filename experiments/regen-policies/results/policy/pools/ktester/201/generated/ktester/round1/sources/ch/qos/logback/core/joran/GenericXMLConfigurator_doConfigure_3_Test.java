package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedConstruction;
import java.io.ByteArrayInputStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
// added import
import ch.qos.logback.core.joran.spi.RuleStore;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_doConfigure_3_Test {

    @Mock
    Context mockContext;

    /**
     * Concrete configurator used for the tests.
     */
    private TestConfigurator configurator;

    /**
     * Concrete subclass of {@link GenericXMLConfigurator} that overrides the
     * protected extension points so that the test can dictate the flow.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        // -----------------------------------------------------------------
        // Flags inspected by the tests
        // -----------------------------------------------------------------
        boolean warnCalled = false;

        boolean errorCalled = false;

        int errorCode = -1;

        boolean modelBuilt = false;

        boolean sanityCheckCalled = false;

        boolean processModelCalled = false;

        boolean safeConfigRegistered = false;

        // -----------------------------------------------------------------
        // Values that the test can preset
        // -----------------------------------------------------------------
        SaxEventRecorder recorderToReturn;

        Model modelToReturn;

        // Exceptions that can be injected
        JoranException populateException;

        JoranException buildModelException;

        JoranException sanityCheckException;

        JoranException processModelException;

        RuntimeException registerSafeException;

        // -----------------------------------------------------------------
        // Overridden hooks to inject test data or throw configured exceptions
        // -----------------------------------------------------------------
        @Override
        public SaxEventRecorder populateSaxEventRecorder(final InputSource inputSource) throws JoranException {
            if (populateException != null) {
                throw populateException;
            }
            return recorderToReturn;
        }

        @Override
        public Model buildModelFromSaxEventList(List<SaxEvent> saxEvents) throws JoranException {
            if (buildModelException != null) {
                throw buildModelException;
            }
            modelBuilt = true;
            return modelToReturn;
        }

//         @Override
//         protected void sanityCheck(Model topModel) throws JoranException {
//             if (sanityCheckException != null) {
//                 // Propagate the original JoranException as the test expects.
//                 throw sanityCheckException;
//             }
//             sanityCheckCalled = true;
//         }

//         @Override
//         public void processModel(Model model) throws JoranException {
//             if (processModelException != null) {
//                 // Propagate the original JoranException as the test expects.
//                 throw processModelException;
//             }
//             processModelCalled = true;
//         }

        @Override
        public void registerSafeConfiguration(Model top) {
            if (registerSafeException != null) {
                throw registerSafeException;
            }
            safeConfigRegistered = true;
        }

        // -----------------------------------------------------------------
        // Capture calls to the protected logging methods from the base class
        // -----------------------------------------------------------------
        @Override
        public void addWarn(String msg) {
            warnCalled = true;
        }

//         @Override
//         public void addError(String msg) {
//             errorCalled = true;
//             // When the base class uses the no‑code overload we still want to expose a
//             // meaningful error code for the test that checks the EMPTY_MODEL_STACK case.
//             this.errorCode = ErrorCodes.EMPTY_MODEL_STACK;
//         }

        // No matching method with errorCode in the superclass, so we cannot use @Override here
        public void addError(String msg, int errorCode) {
            errorCalled = true;
            this.errorCode = errorCode;
        }

        @Override
        public void addError(String msg, Throwable t) {
            errorCalled = true;
        }

        // -----------------------------------------------------------------
        // Implement the abstract method from GenericXMLConfigurator
        // -----------------------------------------------------------------
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // No implicit rule supplier needed for these tests.
        }

        // -----------------------------------------------------------------
        // Implement the other abstract method required by GenericXMLConfigurator
        // -----------------------------------------------------------------
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore ruleStore) {
            // No rule associations needed for the unit tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
    }

    /**
     * Creates a simple {@link SaxEventRecorder} that returns the supplied list.
     */
    private SaxEventRecorder createRecorder(List<?> saxEvents) {
        SaxEventRecorder recorder = mock(SaxEventRecorder.class);
        // The generic type of the list is irrelevant for the test; we only need the size.
        when(recorder.getSaxEventList()).thenReturn((List) saxEvents);
        return recorder;
    }

    /**
     * Verifies that an empty {@link SaxEventRecorder} leads to a warning and early return.
     */
    @Test
    void doConfigure_whenSaxEventListIsEmpty_addsWarnAndReturns() throws Exception {
        // Arrange: recorder that returns an empty list.
        configurator.recorderToReturn = createRecorder(Collections.emptyList());
        // Act
        configurator.doConfigure(new InputSource());
        // Assert
        assertTrue(configurator.warnCalled, "addWarn should have been called for an empty event list");
        assertFalse(configurator.errorCalled, "addError must not be called in this scenario");
        assertFalse(configurator.modelBuilt, "Model building must not be attempted after early exit");
    }

    /**
     * Verifies that a {@code null} model triggers an error and early return.
     */
    @Test
    void doConfigure_whenModelIsNull_addsErrorAndReturns() throws Exception {
        // Arrange: recorder with a non‑empty list (so we get past the empty‑list check).
        SaxEventRecorder dummyRecorder = mock(SaxEventRecorder.class);
        when(dummyRecorder.getSaxEventList()).thenReturn(List.of(mock(SaxEvent.class)));
        configurator.recorderToReturn = dummyRecorder;
        // Force the model builder to return {@code null}.
        configurator.modelToReturn = null;
        // Act
        configurator.doConfigure(new InputSource());
        // Assert
        assertTrue(configurator.errorCalled, "addError should have been called when model is null");
        assertEquals(ErrorCodes.EMPTY_MODEL_STACK, configurator.errorCode, "Error code must match EMPTY_MODEL_STACK");
        assertFalse(configurator.sanityCheckCalled, "sanityCheck must not be invoked when model is null");
        assertFalse(configurator.processModelCalled, "processModel must not be invoked when model is null");
    }

    @Test
    void doConfigure_successfulConfiguration_registersSafeConfigAndFiresSuccessEvent() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        // Mock construction of StatusUtil so that it reports no parsing errors.
        try (MockedConstruction<StatusUtil> mocked = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(true))) {
            configurator.doConfigure(new InputSource());
            assertTrue(configurator.sanityCheckCalled, "sanityCheck must be invoked");
            assertTrue(configurator.processModelCalled, "processModel must be invoked");
            assertTrue(configurator.safeConfigRegistered, "registerSafeConfiguration must be called");
            // start + successful end
            verify(mockContext, times(2)).fireConfigurationEvent(any());
        }
    }

    @Test
    void doConfigure_withParsingErrors_doesNotRegisterSafeConfigAndFiresErrorEvent() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        // StatusUtil reports parsing errors.
        try (MockedConstruction<StatusUtil> mocked = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(false))) {
            configurator.doConfigure(new InputSource());
            assertTrue(configurator.sanityCheckCalled);
            assertTrue(configurator.processModelCalled);
            assertFalse(configurator.safeConfigRegistered, "Safe configuration must NOT be registered");
            // start + error end
            verify(mockContext, times(2)).fireConfigurationEvent(any());
        }
    }

    @Test
    void doConfigure_whenPopulateThrowsJoranException_propagatesException() throws Exception {
        configurator.populateException = new JoranException("populate failed");
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(new InputSource()));
        assertEquals("populate failed", thrown.getMessage());
        // The start event must have been fired before the exception.
        verify(mockContext, times(1)).fireConfigurationEvent(any());
        // No further interactions.
        verifyNoMoreInteractions(mockContext);
    }

    @Test
    void doConfigure_whenBuildModelThrowsJoranException_propagatesException() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.buildModelException = new JoranException("model build failed");
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(new InputSource()));
        assertEquals("model build failed", thrown.getMessage());
        // only start event
        verify(mockContext, times(1)).fireConfigurationEvent(any());
        assertFalse(configurator.sanityCheckCalled);
        assertFalse(configurator.processModelCalled);
    }

    @Test
    void doConfigure_whenSanityCheckThrowsJoranException_propagatesException() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        configurator.sanityCheckException = new JoranException("sanity failed");
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(new InputSource()));
        assertEquals("sanity failed", thrown.getMessage());
        // start only
        verify(mockContext, times(1)).fireConfigurationEvent(any());
        assertFalse(configurator.processModelCalled);
    }

    @Test
    void doConfigure_whenProcessModelThrowsJoranException_propagatesException() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        configurator.processModelException = new JoranException("process failed");
        JoranException thrown = assertThrows(JoranException.class, () -> configurator.doConfigure(new InputSource()));
        assertEquals("process failed", thrown.getMessage());
        // start only
        verify(mockContext, times(1)).fireConfigurationEvent(any());
    }

    @Test
    void doConfigure_whenInputSourceIsNull_throwsNullPointerException() {
        // The default implementation of populateSaxEventRecorder will receive null.
        // Our TestConfigurator does not guard against it, leading to NPE.
        assertThrows(NullPointerException.class, () -> configurator.doConfigure((InputSource) null));
        // start event
        verify(mockContext, times(1)).fireConfigurationEvent(any());
    }

    @Test
    void doConfigure_whenRecorderIsNull_throwsNullPointerException() {
        // simulate null recorder
        configurator.recorderToReturn = null;
        assertThrows(NullPointerException.class, () -> configurator.doConfigure(new InputSource()));
        // start event
        verify(mockContext, times(1)).fireConfigurationEvent(any());
    }

    @Test
    void doConfigure_whenRecorderReturnsNullList_throwsNullPointerException() {
        SaxEventRecorder badRecorder = mock(SaxEventRecorder.class);
        when(badRecorder.getSaxEventList()).thenReturn(null);
        configurator.recorderToReturn = badRecorder;
        assertThrows(NullPointerException.class, () -> configurator.doConfigure(new InputSource()));
        // start event
        verify(mockContext, times(1)).fireConfigurationEvent(any());
    }

    @Test
    void doConfigure_whenRegisterSafeConfigurationThrowsRuntimeException_propagates() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        configurator.registerSafeException = new IllegalStateException("register failed");
        // StatusUtil reports no parsing errors so the code reaches registerSafeConfiguration.
        try (MockedConstruction<StatusUtil> mocked = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(true))) {
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(new InputSource()));
            assertEquals("register failed", thrown.getMessage());
            // only start event
            verify(mockContext, times(1)).fireConfigurationEvent(any());
        }
    }

    @Test
    void doConfigure_whenSuccessEventThrowsRuntimeException_propagates() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        // StatusUtil reports success.
        try (MockedConstruction<StatusUtil> ignored = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(true))) {
            // Make the second call to fireConfigurationEvent (the success end event) throw.
            AtomicInteger callCount = new AtomicInteger(0);
            doAnswer(invocation -> {
                if (callCount.incrementAndGet() == 2) {
                    throw new IllegalStateException("event fire failed");
                }
                return null;
            }).when(mockContext).fireConfigurationEvent(any());
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(new InputSource()));
            assertEquals("event fire failed", thrown.getMessage());
            // sanityCheck, processModel and registerSafeConfiguration must have been executed.
            assertTrue(configurator.sanityCheckCalled);
            assertTrue(configurator.processModelCalled);
            assertTrue(configurator.safeConfigRegistered);
        }
    }

    @Test
    void doConfigure_whenErrorEventThrowsRuntimeException_propagates() throws Exception {
        configurator.recorderToReturn = createRecorder(List.of(mock(SaxEventRecorder.class)));
        configurator.modelToReturn = mock(Model.class);
        // StatusUtil reports parsing errors.
        try (MockedConstruction<StatusUtil> ignored = mockConstruction(StatusUtil.class, (mock, ctx) -> when(mock.noXMLParsingErrorsOccurred(anyLong())).thenReturn(false))) {
            // Second invocation (error end event) throws.
            AtomicInteger callCount = new AtomicInteger(0);
            doAnswer(invocation -> {
                if (callCount.incrementAndGet() == 2) {
                    throw new IllegalStateException("error event failed");
                }
                return null;
            }).when(mockContext).fireConfigurationEvent(any());
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.doConfigure(new InputSource()));
            assertEquals("error event failed", thrown.getMessage());
            assertTrue(configurator.sanityCheckCalled);
            assertTrue(configurator.processModelCalled);
            assertFalse(configurator.safeConfigRegistered);
        }
    }
}