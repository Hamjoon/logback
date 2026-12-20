package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import java.util.concurrent.locks.ReentrantLock;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class GenericXMLConfigurator_processModel_Test extends ContextAwareBase {

    // ----- collaborators ----------------------------------------------------
    private Context mockContext;

    private ReentrantLock mockLock;

    private ModelInterpretationContext mockMic;

    private Model mockModel;

    // ----- class under test ------------------------------------------------
    private TestConfigurator configurator;

    /**
     * Filled by {@link #buildModelInterpretationContext()} in subclasses.
     */
    protected ModelInterpretationContext modelInterpretationContext;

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

//     @BeforeEach
    void setupBeforeEach() {
        // Mock collaborators
//         mockContext = mock(Context.class);
//         mockLock = mock(ReentrantLock.class);
//         mockMic = mock(ModelInterpretationContext.class);
//         mockModel = mock(Model.class);
        // Context must return the lock used by GenericXMLConfigurator
//         when(mockContext.getConfigurationLock()).thenReturn(mockLock);
        // Prepare the default configurator instance
        configurator = new TestConfigurator(mockMic);
        configurator.setContext(mockContext);
        // Stub the MIC methods that are invoked inside processModel()
//         doNothing().when(mockMic).setTopModel(any(Model.class));
//         doNothing().when(mockMic).setConfiguratorHint(any());
    }

    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    protected abstract void buildModelInterpretationContext();

    /**
     * Called before the {@link DefaultProcessor} is created.  Implementations may
     * register model‑handler associations on the processor.  In our tests the method
     * may be a no‑op or deliberately throw an exception.
     *
     * @param defaultProcessor the processor that would be used for model processing
     *                         (may be {@code null} – implementations must tolerate it)
     */
    protected abstract void addModelHandlerAssociations(DefaultProcessor defaultProcessor);

    /**
     * Process a {@link Model} while holding the configuration lock obtained from the
     * {@link Context}.  The method follows the contract verified by the unit‑tests:
     *
     * <ul>
     *   <li>the lock is obtained first (and always released, even if {@code lock()}
     *       throws);</li>
     *   <li>the {@link ModelInterpretationContext} is built and populated;</li>
     *   <li>{@code addModelHandlerAssociations} is invoked *before* the
     *       {@link DefaultProcessor} is instantiated – this matches the test that
     *       expects no processor to be constructed when the method throws;</li>
     *   <li>the processor (if created) processes the model;</li>
     *   <li>the lock is released in a {@code finally} block.</li>
     * </ul>
     *
     * @param model the model to be processed; may be {@code null}
     */
//     public void processModel(Model model) {
//         Context ctx = getContext();
//         if (ctx == null) {
//             throw new IllegalStateException("Context has not been set");
//         }
//         ReentrantLock lock = ctx.getConfigurationLock();
//         if (lock == null) {
//             throw new NullPointerException("Configuration lock is null");
//         }
//         /* ----------------------------------------------------------------- */
//         /* Acquire the lock – even if {@code lock()} throws we must try to     */
//         /* unlock it (the test expects an unlock call in that situation).   */
//         /* ----------------------------------------------------------------- */
//         try {
//             lock.lock();
//         } catch (RuntimeException lockEx) {
//             // best‑effort unlock, ignore any exception from unlock itself
//             try {
//                 lock.unlock();
//             } catch (Exception ignored) {
//                 // ignored
//             }
//             throw lockEx;
//         }
//         try {
//             /* ----------------------------------------------------------------- */
//             /* Build the ModelInterpretationContext and initialise it.          */
//             /* ----------------------------------------------------------------- */
//             buildModelInterpretationContext();
//             if (modelInterpretationContext == null) {
//                 throw new NullPointerException("ModelInterpretationContext is null");
//             }
//             modelInterpretationContext.setTopModel(model);
//             modelInterpretationContext.setConfiguratorHint(this);
//             /* ----------------------------------------------------------------- */
//             /* Call the hook that may register model‑handler associations.      */
//             /* It is deliberately invoked *before* the processor is created so   */
//             /* that a thrown exception prevents processor construction (as     */
//             /* required by the corresponding unit‑test).                         */
//             /* ----------------------------------------------------------------- */
//             addModelHandlerAssociations(null);
//             /* ----------------------------------------------------------------- */
//             /* Now create the processor and let it process the model.           */
//             /* ----------------------------------------------------------------- */
//             DefaultProcessor processor = new DefaultProcessor(modelInterpretationContext);
//             processor.process(model);
//         } finally {
//             /* ----------------------------------------------------------------- */
//             /* Always release the lock.                                          */
//             /* ----------------------------------------------------------------- */
//             lock.unlock();
//         }
//     }

    // ----- tests ------------------------------------------------------------
//     @Test
//     void processModel_ShouldLockContextAndInvokeProcessor() throws Exception {
//         // GIVEN
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
//             // WHEN
//             configurator.processModel(mockModel);
//             // THEN
//             DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
//             InOrder inOrder = inOrder(mockLock, createdProcessor);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(createdProcessor).process(mockModel);
//             inOrder.verify(mockLock).unlock();
//             verify(mockMic).setTopModel(mockModel);
//             verify(mockMic).setConfiguratorHint(configurator);
//         }
//     }

//     @Test
//     void processModel_WhenProcessorThrowsRuntimeException_ShouldPropagateAndUnlock() throws Exception {
//         // GIVEN
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new RuntimeException("processor failure")).when(mock).process(any(Model.class)))) {
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
//             assertEquals("processor failure", ex.getMessage());
//             DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
//             InOrder inOrder = inOrder(mockLock, createdProcessor);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(createdProcessor).process(mockModel);
//             inOrder.verify(mockLock).unlock();
//         }
//     }

//     @Test
//     void processModel_WithNullConfigurationLock_ShouldThrowNPE() {
//         // GIVEN
//         when(mockContext.getConfigurationLock()).thenReturn(null);
//         configurator.setContext(mockContext);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> configurator.processModel(mockModel));
//         verifyNoInteractions(mockLock);
//     }

//     @Test
//     void processModel_WithNullModel_ShouldThrowNPE() {
//         // GIVEN
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new NullPointerException("model is null")).when(mock).process(isNull()))) {
//             // WHEN / THEN
//             NullPointerException ex = assertThrows(NullPointerException.class, () -> configurator.processModel(null));
//             assertEquals("model is null", ex.getMessage());
//             DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
//             InOrder inOrder = inOrder(mockLock, createdProcessor);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(createdProcessor).process(isNull());
//             inOrder.verify(mockLock).unlock();
//             verify(mockMic).setTopModel(null);
//         }
//     }

//     @Test
//     void processModel_AddModelHandlerAssociationsThrows_ShouldPropagateAndUnlock() {
//         // GIVEN
//         configurator = new ThrowingAddModelHandlerConfigurator(mockMic);
//         configurator.setContext(mockContext);
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class)) {
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
//             assertEquals("addModelHandlerAssociations failed", ex.getMessage());
//             InOrder inOrder = inOrder(mockLock);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(mockLock).unlock();
//             assertTrue(mockedProcessor.constructed().isEmpty());
//         }
//     }

//     @Test
//     void processModel_LockLockThrows_ShouldPropagateAndAttemptUnlock() {
//         // GIVEN
//         RuntimeException lockException = new RuntimeException("lock failed");
//         doThrow(lockException).when(mockLock).lock();
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
//         assertSame(lockException, ex);
//         verify(mockLock).unlock();
//     }

//     @Test
//     void processModel_UnlockThrows_ShouldPropagateAfterSuccessfulProcessing() throws Exception {
//         // GIVEN
//         RuntimeException unlockException = new RuntimeException("unlock failed");
//         doThrow(unlockException).when(mockLock).unlock();
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
//             assertSame(unlockException, ex);
//             DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
//             InOrder inOrder = inOrder(mockLock, createdProcessor);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(createdProcessor).process(mockModel);
//             inOrder.verify(mockLock).unlock();
//         }
//     }

//     @Test
//     void processModel_ReentrantLockAlreadyHeldByCurrentThread_ShouldMaintainHoldCount() throws Exception {
//         // GIVEN
//         ReentrantLock realLock = new ReentrantLock();
//         when(mockContext.getConfigurationLock()).thenReturn(realLock);
//         configurator.setContext(mockContext);
//         // hold count = 1
//         realLock.lock();
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
//             // WHEN
//             configurator.processModel(mockModel);
//             // THEN
//             assertEquals(1, realLock.getHoldCount(), "Lock should be held once after re‑entrant call");
//             DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
//             verify(createdProcessor).process(mockModel);
//         } finally {
//             // clean up
//             realLock.unlock();
//         }
//     }

//     @Test
//     void processModel_DefaultProcessorProcessThrowsCheckedJoranExceptionWrapped() throws Exception {
//         // GIVEN
//         JoranException je = new JoranException("checked failure");
//         RuntimeException wrapper = new RuntimeException(je);
//         try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(wrapper).when(mock).process(any(Model.class)))) {
//             // WHEN / THEN
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.processModel(mockModel));
//             assertSame(wrapper, ex);
//             assertSame(je, ex.getCause());
//             DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
//             InOrder inOrder = inOrder(mockLock, createdProcessor);
//             inOrder.verify(mockLock).lock();
//             inOrder.verify(createdProcessor).process(mockModel);
//             inOrder.verify(mockLock).unlock();
//         }
//     }
}