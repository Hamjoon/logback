package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.mockito.*;
import org.mockito.Mock;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_processModel_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    Model mockModel;

    // context.  It does not need any special behaviour.
    private final Object configurationLock = new Object();

    // concrete configurator used in the tests
    TestConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}
     * required for testing the {@code processModel} method.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        // Allows the test to inject a mock ModelInterpretationContext.
        private ModelInterpretationContext injectedMic;

        void setMockModelInterpretationContext(ModelInterpretationContext mic) {
            this.injectedMic = mic;
        }

        @Override
        protected void buildModelInterpretationContext() {
            // Use the injected mock if present; otherwise fall back to a real one.
            this.modelInterpretationContext = (injectedMic != null) ? injectedMic : new ModelInterpretationContext(context);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // No rules needed for this unit test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier required for the test.
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry registry) {
            // No default nested component rules needed for this test.
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No additional model‑handler associations are required for the test.
        }

        @Override
        public void processModel(Model model) {
            super.processModel(model);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise mocks and the concrete configurator
        when(mockContext.getConfigurationLock()).thenReturn(configurationLock);
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions between tests.
        Mockito.reset(mockContext, mockMic, mockModel);
    }

    /**
     * Utility to read a (possibly non‑public) field via reflection.
     */
    private static Object getFieldValue(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void processModel_shouldBuildContextAndDelegateToDefaultProcessor() throws JoranException {
        // Arrange -----------------------------------------------------------
        configurator.setMockModelInterpretationContext(mockMic);
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            // Act -------------------------------------------------------------
            configurator.processModel(mockModel);
            // Assert ----------------------------------------------------------
            // 1. The ModelInterpretationContext should receive the top model.
            verify(mockMic, times(1)).setTopModel(mockModel);
            // 2. The configurator should be set as the configurator hint.
            verify(mockMic, times(1)).setConfiguratorHint(configurator);
            // 3. Exactly one DefaultProcessor must have been instantiated.
            assertEquals(1, mockedProcessor.constructed().size(), "DefaultProcessor should be constructed once");
            DefaultProcessor createdProcessor = mockedProcessor.constructed().get(0);
            // 4. The constructor arguments must be the context and the mock MIC.
            assertSame(mockContext, getFieldValue(createdProcessor, "context"), "DefaultProcessor should receive the configurator's context");
            assertSame(mockMic, getFieldValue(createdProcessor, "modelInterpretationContext"), "DefaultProcessor should receive the configurator's ModelInterpretationContext");
            // 5. The processor's process method must have been invoked with the model.
            verify(createdProcessor, times(1)).process(mockModel);
        }
    }

    @Test
    void processModel_normalExecution_shouldBuildContextAndDelegateToDefaultProcessor() throws JoranException {
        // inject a mock ModelInterpretationContext so that we can verify interactions
        configurator.setMockModelInterpretationContext(mockMic);
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            configurator.processModel(mockModel);
            // 1) top model set
            verify(mockMic, times(1)).setTopModel(mockModel);
            // 2) configurator hint set
            verify(mockMic, times(1)).setConfiguratorHint(configurator);
            // 3) DefaultProcessor created exactly once with correct ctor args
            assertEquals(1, mockedProcessor.constructed().size(), "DefaultProcessor should be constructed once");
            DefaultProcessor created = mockedProcessor.constructed().get(0);
            assertSame(mockContext, getFieldValue(created, "context"), "DefaultProcessor must receive the configurator's context");
            assertSame(mockMic, getFieldValue(created, "modelInterpretationContext"), "DefaultProcessor must receive the configurator's ModelInterpretationContext");
            // 4) process(..) invoked once
            verify(created, times(1)).process(mockModel);
        }
    }

    @Test
    void processModel_nullModel_shouldThrowNullPointerException() {
        configurator.setMockModelInterpretationContext(mockMic);
        assertThrows(NullPointerException.class, () -> configurator.processModel(null));
    }

    @Test
    void processModel_nullContext_shouldThrowNullPointerException() {
        // Do NOT set a context on the configurator
        // context stays null
        TestConfigurator cfgWithoutContext = new TestConfigurator();
        cfgWithoutContext.setMockModelInterpretationContext(mockMic);
        assertThrows(NullPointerException.class, () -> cfgWithoutContext.processModel(mockModel));
    }

    @Test
    void processModel_defaultProcessorThrowsRuntimeException_shouldPropagate() {
        configurator.setMockModelInterpretationContext(mockMic);
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doThrow(new IllegalStateException("processor failure")).when(mock).process(any(Model.class)))) {
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.processModel(mockModel));
            assertEquals("processor failure", ex.getMessage());
        }
    }

    @Test
    void processModel_synchronizationVerification() throws Exception {
        // Use a real lock object that we can monitor with a latch.
        final Object lock = new Object();
        when(mockContext.getConfigurationLock()).thenReturn(lock);
        configurator.setMockModelInterpretationContext(mockMic);
        // Latch that the background thread will count down after acquiring the lock.
        CountDownLatch enteredLatch = new CountDownLatch(1);
        CountDownLatch releaseLatch = new CountDownLatch(1);
        Thread contender = new Thread(() -> {
            synchronized (lock) {
                // we have entered after processModel released the lock
                enteredLatch.countDown();
                try {
                    // keep the lock for a short moment to prove ordering
                    releaseLatch.await(2, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                }
            }
        });
        contender.start();
        // While the contender is waiting, invoke processModel – it should acquire the same lock first.
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            configurator.processModel(mockModel);
        }
        // At this point the contender should have been able to acquire the lock.
        assertTrue(enteredLatch.await(2, TimeUnit.SECONDS), "Contender thread should acquire the lock after processModel releases it");
        // clean up
        releaseLatch.countDown();
        contender.join();
    }

    @Test
    void processModel_multipleSequentialInvocations_eachCallProcessesOnce() throws JoranException {
        configurator.setMockModelInterpretationContext(mockMic);
        try (MockedConstruction<DefaultProcessor> mockedProcessor = mockConstruction(DefaultProcessor.class, (mock, ctx) -> doNothing().when(mock).process(any(Model.class)))) {
            // first call
            configurator.processModel(mockModel);
            // second call with a different mock model
            Model secondModel = mock(Model.class);
            configurator.processModel(secondModel);
            // Two processors should have been constructed (one per call)
            assertEquals(2, mockedProcessor.constructed().size(), "Two DefaultProcessor instances expected for two invocations");
            // Verify each processor received the correct model
            verify(mockedProcessor.constructed().get(0), times(1)).process(mockModel);
            verify(mockedProcessor.constructed().get(1), times(1)).process(secondModel);
        }
    }

    @Test
    void processModel_buildModelInterpretationContextLeavesMicNull_shouldThrowNullPointerException() {
        // Spy the configurator and stub the protected method to do nothing.
        TestConfigurator spyCfg = Mockito.spy(new TestConfigurator());
        spyCfg.setContext(mockContext);
        // leaves modelInterpretationContext null
        doNothing().when(spyCfg).buildModelInterpretationContext();
        assertThrows(NullPointerException.class, () -> spyCfg.processModel(mockModel));
    }

    @Test
    void processModel_contextReturnsNullLock_shouldThrowNullPointerException() {
        when(mockContext.getConfigurationLock()).thenReturn(null);
        configurator.setMockModelInterpretationContext(mockMic);
        assertThrows(NullPointerException.class, () -> configurator.processModel(mockModel));
    }

    @Test
    void processModel_addModelHandlerAssociationsThrows_shouldPropagateException() {
        // Spy configurator and make addModelHandlerAssociations throw
        TestConfigurator spyCfg = Mockito.spy(new TestConfigurator());
        spyCfg.setContext(mockContext);
        spyCfg.setMockModelInterpretationContext(mockMic);
        doThrow(new IllegalStateException("addModelHandlerAssociations failure")).when(spyCfg).addModelHandlerAssociations(any(DefaultProcessor.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyCfg.processModel(mockModel));
        assertEquals("addModelHandlerAssociations failure", ex.getMessage());
    }

    @Test
    void processModel_buildModelInterpretationContextThrows_shouldPropagateException() {
        TestConfigurator spyCfg = Mockito.spy(new TestConfigurator());
        spyCfg.setContext(mockContext);
        doThrow(new IllegalStateException("buildModelInterpretationContext failure")).when(spyCfg).buildModelInterpretationContext();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyCfg.processModel(mockModel));
        assertEquals("buildModelInterpretationContext failure", ex.getMessage());
    }

    @Test
    void processModel_setConfiguratorHintThrows_shouldPropagateException() {
        // mock MIC where setConfiguratorHint throws
        ModelInterpretationContext micThrowing = mock(ModelInterpretationContext.class);
        doThrow(new IllegalArgumentException("setConfiguratorHint failure")).when(micThrowing).setConfiguratorHint(any());
        configurator.setMockModelInterpretationContext(micThrowing);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configurator.processModel(mockModel));
        assertEquals("setConfiguratorHint failure", ex.getMessage());
    }
}
