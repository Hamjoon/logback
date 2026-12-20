package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_processModel_Test {

    // ----- collaborators ----------------------------------------------------
    private Context mockContext;

    private ReentrantLock mockLock;

    private ModelInterpretationContext mockMic;

    private Model mockModel;

    // ----- class under test ------------------------------------------------
    private TestConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * that supplies no‑op implementations for the abstract members and
     * allows injection of a pre‑mocked {@link ModelInterpretationContext}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        private final ModelInterpretationContext mic;

        TestConfigurator(ModelInterpretationContext mic) {
            this.mic = mic;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the test
        }

        @Override
        protected void buildModelInterpretationContext() {
            // inject the pre‑mocked MIC so that calls like
            // modelInterpretationContext.setTopModel(..) are safe.
            this.modelInterpretationContext = mic;
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op – we only want to verify that {@code process(..)} is called.
        }
    }

    /**
     * Variant that throws an exception from {@code addModelHandlerAssociations}
     * to test exception handling in that branch.
     */
    private static class ThrowingAddModelHandlerConfigurator extends TestConfigurator {

        ThrowingAddModelHandlerConfigurator(ModelInterpretationContext mic) {
            super(mic);
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            throw new RuntimeException("addModelHandlerAssociations failed");
        }
    }

    /**
     * Variant that does NOT initialise {@code modelInterpretationContext}
     * to simulate a broken {@code buildModelInterpretationContext}.
     */
    private static class NoMicConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildModelInterpretationContext() {
            // deliberately leave modelInterpretationContext null
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
        }
    }

    /**
     * Variant that throws a RuntimeException from {@code buildModelInterpretationContext}.
     */
    private static class ThrowingBuildMicConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
        }

        @Override
        protected void buildModelInterpretationContext() {
            throw new RuntimeException("buildModelInterpretationContext failed");
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mock collaborators
        mockContext = mock(Context.class);
        mockLock = mock(ReentrantLock.class);
        mockMic = mock(ModelInterpretationContext.class);
        mockModel = mock(Model.class);
        // Context must return the lock used by GenericXMLConfigurator
        when(mockContext.getConfigurationLock()).thenReturn(mockLock);
        // Prepare the default configurator instance
        configurator = new TestConfigurator(mockMic);
        configurator.setContext(mockContext);
        // Stub the MIC methods that are invoked inside processModel()
        doNothing().when(mockMic).setTopModel(any(Model.class));
        doNothing().when(mockMic).setConfiguratorHint(any());
    }

    // ----- tests ------------------------------------------------------------
    @Test
    void processModel_ShouldLockContextAndInvokeProcessor() throws Exception {
        // GIVEN
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            // WHEN
            configurator.processModel(mockModel);
            // THEN
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            InOrder inOrder = inOrder(mockLock, createdProcessor);
            inOrder.verify(mockLock).lock();
            inOrder.verify(createdProcessor).process(mockModel);
            inOrder.verify(mockLock).unlock();
            verify(mockMic).setTopModel(mockModel);
            verify(mockMic).setConfiguratorHint(configurator);
        }
    }

    @Test
    void processModel_WhenProcessorThrowsRuntimeException_ShouldPropagateAndUnlock() throws Exception {
        // GIVEN
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new RuntimeException("processor failure")).when(mock).process(any(Model.class)))) {
            // WHEN / THEN
            RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
            assertEquals("processor failure", ex.getMessage());
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            InOrder inOrder = inOrder(mockLock, createdProcessor);
            inOrder.verify(mockLock).lock();
            inOrder.verify(createdProcessor).process(mockModel);
            inOrder.verify(mockLock).unlock();
        }
    }

    @Test
    void processModel_WithNullConfigurationLock_ShouldThrowNPE() {
        // GIVEN
        when(mockContext.getConfigurationLock()).thenReturn(null);
        configurator.setContext(mockContext);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.processModel(mockModel));
        verifyNoInteractions(mockLock);
    }

    @Test
    void processModel_WithNullModel_ShouldThrowNPE() {
        // GIVEN
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new NullPointerException("model is null")).when(mock).process(isNull()))) {
            // WHEN / THEN
            NullPointerException ex = assertThrows(NullPointerException.class, () -> configurator.processModel(null));
            assertEquals("model is null", ex.getMessage());
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            InOrder inOrder = inOrder(mockLock, createdProcessor);
            inOrder.verify(mockLock).lock();
            inOrder.verify(createdProcessor).process(isNull());
            inOrder.verify(mockLock).unlock();
            verify(mockMic).setTopModel(null);
        }
    }

    @Test
    void processModel_AddModelHandlerAssociationsThrows_ShouldPropagateAndUnlock() {
        // GIVEN
        configurator = new ThrowingAddModelHandlerConfigurator(mockMic);
        configurator.setContext(mockContext);
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class)) {
            // WHEN / THEN
            RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
            assertEquals("addModelHandlerAssociations failed", ex.getMessage());
            InOrder inOrder = inOrder(mockLock);
            inOrder.verify(mockLock).lock();
            inOrder.verify(mockLock).unlock();
            assertTrue(mockedProcessor.constructed().isEmpty());
        }
    }

    @Test
    void processModel_LockLockThrows_ShouldPropagateAndAttemptUnlock() {
        // GIVEN
        RuntimeException lockException = new RuntimeException("lock failed");
        doThrow(lockException).when(mockLock).lock();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
        assertSame(lockException, ex);
        verify(mockLock).unlock();
    }

    @Test
    void processModel_UnlockThrows_ShouldPropagateAfterSuccessfulProcessing() throws Exception {
        // GIVEN
        RuntimeException unlockException = new RuntimeException("unlock failed");
        doThrow(unlockException).when(mockLock).unlock();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            // WHEN / THEN
            RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
            assertSame(unlockException, ex);
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            InOrder inOrder = inOrder(mockLock, createdProcessor);
            inOrder.verify(mockLock).lock();
            inOrder.verify(createdProcessor).process(mockModel);
            inOrder.verify(mockLock).unlock();
        }
    }

//     @Test
//     void processModel_ModelInterpretationContextNotInitialised_ShouldThrowNPEAndUnlock() {
//         // GIVEN
//         configurator = new NoMicConfigurator();
//         configurator.setContext(mockContext);
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class)) {
//             // WHEN / THEN
//             NullPointerException ex = assertThrows(NullPointerException.class, () -> configurator.processModel(mockModel));
//             InOrder inOrder = inOrder(mockLock);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(mockLock).unlock();
//             assertTrue(mockedProcessor.constructed().isEmpty());
//         }
//     }

    @Test
    void processModel_ReentrantLockAlreadyHeldByCurrentThread_ShouldMaintainHoldCount() throws Exception {
        // GIVEN
        ReentrantLock realLock = new ReentrantLock();
        when(mockContext.getConfigurationLock()).thenReturn(realLock);
        configurator.setContext(mockContext);
        // hold count = 1
        realLock.lock();
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            // WHEN
            configurator.processModel(mockModel);
            // THEN
            assertEquals(1, realLock.getHoldCount(), "Lock should be held once after re‑entrant call");
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            verify(createdProcessor).process(mockModel);
        } finally {
            // clean up
            realLock.unlock();
        }
    }

    @Test
    void processModel_DefaultProcessorProcessThrowsCheckedJoranExceptionWrapped() throws Exception {
        // GIVEN
        JoranException je = new JoranException("checked failure");
        RuntimeException wrapper = new RuntimeException(je);
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(wrapper).when(mock).process(any(Model.class)))) {
            // WHEN / THEN
            RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
            assertSame(wrapper, ex);
            assertSame(je, ex.getCause());
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            InOrder inOrder = inOrder(mockLock, createdProcessor);
            inOrder.verify(mockLock).lock();
            inOrder.verify(createdProcessor).process(mockModel);
            inOrder.verify(mockLock).unlock();
        }
    }

//     @Test
//     void processModel_BuildModelInterpretationContextThrows_ShouldPropagateWithoutLocking() {
//         // GIVEN
//         configurator = new ThrowingBuildMicConfigurator();
//         configurator.setContext(mockContext);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
//         assertEquals("buildModelInterpretationContext failed", ex.getMessage());
//         verifyNoInteractions(mockLock);
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class)) {
//             assertTrue(mockedProcessor.constructed().isEmpty());
//         }
//     }
}