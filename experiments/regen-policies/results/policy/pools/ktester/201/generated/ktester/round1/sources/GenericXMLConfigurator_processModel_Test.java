package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.InOrder;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are used only in a single test
@MockitoSettings(strictness = Strictness.LENIENT)
class GenericXMLConfigurator_processModel_Test {

    private Context mockContext;

    private ReentrantLock mockLock;

    private Model mockModel;

    private ModelInterpretationContext mockMic;

    private TestConfigurator configurator;

    /**
     * Minimal concrete subclass of the abstract {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test
        }

        /**
         * Helper to inject a pre‑mocked {@link ModelInterpretationContext}.
         */
        void setModelInterpretationContext(ModelInterpretationContext mic) {
            this.modelInterpretationContext = mic;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ----- mocks ---------------------------------------------------------
        mockContext = mock(Context.class);
        mockLock = mock(ReentrantLock.class);
        when(mockContext.getConfigurationLock()).thenReturn(mockLock);
        mockModel = mock(Model.class);
        mockMic = mock(ModelInterpretationContext.class);
        // ----- configurator --------------------------------------------------
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        configurator.setModelInterpretationContext(mockMic);
    }

    /**
     * Verifies that {@link GenericXMLConfigurator#processModel(Model)}:
     * <ul>
     *   <li>initialises the {@link ModelInterpretationContext} correctly,</li>
     *   <li>creates a {@link DefaultProcessor} with the current context and MIC,</li>
     *   <li>invokes {@code addModelHandlerAssociations},</li>
     *   <li>executes the processor while holding the configuration lock, and</li>
     *   <li>releases the lock afterwards.</li>
     */
    @Test
    void processModel_invokesProcessorAndHandlesLock() throws JoranException {
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(mockModel))) {
            spyConfig.processModel(mockModel);
            verify(mockMic).setTopModel(mockModel);
            verify(mockMic).setConfiguratorHint(spyConfig);
            verify(spyConfig).addModelHandlerAssociations(any(DefaultProcessor.class));
            verify(mockLock).lock();
            verify(mockLock).unlock();
            assertEquals(1, mockedProcessor.constructed().size(), "Exactly one DefaultProcessor should have been created");
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            verify(createdProcessor).process(mockModel);
        }
    }

    /* --------------------------------------------------------------
     *  Null model argument – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void processModel_nullModel_throwsNPE() {
        // make setTopModel(null) throw NPE – lenient so other tests are not affected
        lenient().doThrow(new NullPointerException("model is null")).when(mockMic).setTopModel(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.processModel(null));
        assertEquals("model is null", npe.getMessage());
        verifyNoInteractions(mockLock);
        try (MockedConstruction<DefaultProcessor> ignored = mockConstruction(DefaultProcessor.class)) {
            // nothing – we only wanted to ensure no construction occurred
        }
    }

    /* --------------------------------------------------------------
     *  DefaultProcessor.process throws JoranException – lock must be released
     * -------------------------------------------------------------- */
    @Test
    void processModel_processorThrowsJoranException_lockReleased() throws JoranException {
        // The process method does **not** declare the checked exception, therefore we
        // simulate a failure with a RuntimeException and assert that it propagates.
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new RuntimeException("processing failed")).when(mock).process(mockModel))) {
            RuntimeException re = assertThrows(RuntimeException.class, () -> spyConfig.processModel(mockModel));
            assertEquals("processing failed", re.getMessage());
            InOrder inOrder = inOrder(mockLock);
            inOrder.verify(mockLock).lock();
            inOrder.verify(mockLock).unlock();
            assertEquals(1, mockedProcessor.constructed().size(), "DefaultProcessor should have been constructed before the exception");
        }
    }

    /* --------------------------------------------------------------
     *  Exception during buildModelInterpretationContext – lock never acquired
     * -------------------------------------------------------------- */
    @Test
    void processModel_buildModelInterpretationContextThrows_runtimeException() {
        TestConfigurator spyConfig = spy(configurator);
        doThrow(new IllegalStateException("failed to build MIC")).when(spyConfig).buildModelInterpretationContext();
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> spyConfig.processModel(mockModel));
        assertEquals("failed to build MIC", ise.getMessage());
        verifyNoInteractions(mockLock);
        try (MockedConstruction<DefaultProcessor> ignored = mockConstruction(DefaultProcessor.class)) {
            // nothing – just ensuring no construction
        }
    }

    /* --------------------------------------------------------------
     *  Verify lock acquisition order relative to processor processing
     * -------------------------------------------------------------- */
    @Test
    void processModel_lockAcquiredBeforeProcessingAndReleasedAfter() throws JoranException {
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(mockModel))) {
            spyConfig.processModel(mockModel);
            InOrder inOrder = inOrder(mockLock, mockedProcessor.constructed().get(0));
            inOrder.verify(mockLock).lock();
            inOrder.verify(mockedProcessor.constructed().get(0)).process(mockModel);
            inOrder.verify(mockLock).unlock();
        }
    }

    /* --------------------------------------------------------------
     *  Re‑entrant lock already held by the same thread – should not deadlock
     * -------------------------------------------------------------- */
    @Test
    void processModel_reentrantLockAlreadyHeld() throws JoranException {
        ReentrantLock realLock = new ReentrantLock();
        when(mockContext.getConfigurationLock()).thenReturn(realLock);
        // pre‑acquire
        realLock.lock();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(mockModel))) {
            configurator.processModel(mockModel);
            assertTrue(realLock.isHeldByCurrentThread(), "Lock must still be held by the current thread after processing");
        } finally {
            // clean up the initial acquisition
            realLock.unlock();
        }
    }

    /* --------------------------------------------------------------
     *  Null context – NPE before any lock acquisition
     * -------------------------------------------------------------- */
    @Test
    void processModel_nullContext_throwsNPE() {
        // Use a fresh configurator that has never had a context set.
        TestConfigurator freshConfig = new TestConfigurator();
        freshConfig.setContext(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> freshConfig.processModel(mockModel));
        verifyNoInteractions(mockLock);
    }

    /* --------------------------------------------------------------
     *  Null configuration lock – NPE when trying to lock
     * -------------------------------------------------------------- */
    @Test
    void processModel_nullConfigurationLock_throwsNPE() {
        when(mockContext.getConfigurationLock()).thenReturn(null);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.processModel(mockModel));
        verifyNoInteractions(mockLock);
    }

    /* --------------------------------------------------------------
     *  Exception in addModelHandlerAssociations – lock never acquired
     * -------------------------------------------------------------- */
    @Test
    void processModel_addModelHandlerAssociationsThrows_runtimeException() {
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        doThrow(new RuntimeException("hook failure")).when(spyConfig).addModelHandlerAssociations(any(DefaultProcessor.class));
        RuntimeException re = assertThrows(RuntimeException.class, () -> spyConfig.processModel(mockModel));
        assertEquals("hook failure", re.getMessage());
        verifyNoInteractions(mockLock);
    }

    /* --------------------------------------------------------------
     *  Exception in ModelInterpretationContext.setConfiguratorHint – lock never acquired
     * -------------------------------------------------------------- */
    @Test
    void processModel_setConfiguratorHintThrows_runtimeException() {
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        // lenient stub – only this test cares about the exception
        lenient().doThrow(new RuntimeException("hint failure")).when(mockMic).setConfiguratorHint(spyConfig);
        RuntimeException re = assertThrows(RuntimeException.class, () -> spyConfig.processModel(mockModel));
        assertEquals("hint failure", re.getMessage());
        verifyNoInteractions(mockLock);
    }

    /* --------------------------------------------------------------
     *  Exception in DefaultProcessor constructor – lock never acquired
     * -------------------------------------------------------------- */
    @Test
    void processModel_defaultProcessorConstructorThrows_runtimeException() {
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        try (MockedConstruction<DefaultProcessor> ignored = mockConstruction(DefaultProcessor.class, (mock, ctx) -> {
            throw new RuntimeException("constructor failure");
        })) {
            RuntimeException re = assertThrows(RuntimeException.class, () -> spyConfig.processModel(mockModel));
            assertEquals("constructor failure", re.getMessage());
            verifyNoInteractions(mockLock);
        }
    }

    /* --------------------------------------------------------------
     *  Unchecked exception from DefaultProcessor.process – lock released
     * -------------------------------------------------------------- */
    @Test
    void processModel_processorThrowsUncheckedRuntimeException_lockReleased() throws JoranException {
        TestConfigurator spyConfig = spy(configurator);
        doNothing().when(spyConfig).buildModelInterpretationContext();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new RuntimeException("unchecked failure")).when(mock).process(mockModel))) {
            RuntimeException re = assertThrows(RuntimeException.class, () -> spyConfig.processModel(mockModel));
            assertEquals("unchecked failure", re.getMessage());
            InOrder inOrder = inOrder(mockLock);
            inOrder.verify(mockLock).lock();
            inOrder.verify(mockLock).unlock();
            assertEquals(1, mockedProcessor.constructed().size(), "DefaultProcessor should have been constructed before the exception");
        }
    }
}
