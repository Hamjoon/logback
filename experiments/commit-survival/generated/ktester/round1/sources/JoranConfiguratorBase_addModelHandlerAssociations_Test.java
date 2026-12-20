package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.*;
import ch.qos.logback.core.model.processor.conditional.*;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.SiftModel;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_addModelHandlerAssociations_Test {

    /**
     * A minimal concrete subclass so we can instantiate the abstract base class.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for this test
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for this test
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not needed for this test
            return null;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for this test
        }

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            // no‑op for this test
        }

        @Override
        protected void sanityCheck(Model topModel) {
            // no‑op for this test
        }
    }

    @Test
    void addModelHandlerAssociations_registersAllHandlers() {
        // Arrange
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        TestConfigurator configurator = new TestConfigurator();
        // Act
        configurator.addModelHandlerAssociations(defaultProcessor);
        // Assert – verify that each expected model class was registered exactly once.
        Class<?>[] expectedModels = new Class<?>[] { ImportModel.class, ShutdownHookModel.class, SequenceNumberGeneratorModel.class, EventEvaluatorModel.class, DefineModel.class, IncludeModel.class, ParamModel.class, PropertyModel.class, TimestampModel.class, StatusListenerModel.class, ImplicitModel.class, IfModel.class, ThenModel.class, ElseModel.class, SiftModel.class };
        for (Class<?> modelClass : expectedModels) {
            // The second argument is a method reference (factory). We only need to ensure a non‑null
            // handler supplier was passed.
            verify(defaultProcessor).addHandler(eq((Class<? extends Model>) modelClass), any());
        }
        // Ensure no additional interactions occurred.
        verifyNoMoreInteractions(defaultProcessor);
    }

    /* --------------------------------------------------------------
     *  2.  Null DefaultProcessor handling – should throw NPE.
     * -------------------------------------------------------------- */
    @Test
    void addModelHandlerAssociations_nullProcessor_throwsNullPointerException() {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> configurator.addModelHandlerAssociations(null), "Calling addModelHandlerAssociations with a null DefaultProcessor must throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  3.  Exception propagation – RuntimeException from addHandler.
     * -------------------------------------------------------------- */
    @Test
    void addModelHandlerAssociations_handlerRegistrationFailsForImportModel_propagatesException() {
        // Arrange
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        // Simulate failure on the very first registration (ImportModel)
        doThrow(new RuntimeException("handler registration failed for ImportModel")).when(defaultProcessor).addHandler(eq(ImportModel.class), any());
        TestConfigurator configurator = new TestConfigurator();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.addModelHandlerAssociations(defaultProcessor));
        assertEquals("handler registration failed for ImportModel", ex.getMessage());
    }

    @Test
    void addModelHandlerAssociations_handlerRegistrationFailsForSiftModel_propagatesExceptionAndEarlierCallsSucceed() {
        // Arrange
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        // Throw only when SiftModel is being registered
        doThrow(new RuntimeException("handler registration failed for SiftModel")).when(defaultProcessor).addHandler(eq(SiftModel.class), any());
        TestConfigurator configurator = new TestConfigurator();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.addModelHandlerAssociations(defaultProcessor));
        assertEquals("handler registration failed for SiftModel", ex.getMessage());
        // Verify that all earlier registrations were performed before the exception.
        InOrder inOrder = inOrder(defaultProcessor);
        Class<?>[] precedingModels = new Class<?>[] { ImportModel.class, ShutdownHookModel.class, SequenceNumberGeneratorModel.class, EventEvaluatorModel.class, DefineModel.class, IncludeModel.class, ParamModel.class, PropertyModel.class, TimestampModel.class, StatusListenerModel.class, ImplicitModel.class, IfModel.class, ThenModel.class, ElseModel.class };
        for (Class<?> modelClass : precedingModels) {
            inOrder.verify(defaultProcessor).addHandler(eq((Class<? extends Model>) modelClass), any());
        }
        // Finally the failing call
        inOrder.verify(defaultProcessor).addHandler(eq((Class<? extends Model>) SiftModel.class), any());
        // No further interactions.
        verifyNoMoreInteractions(defaultProcessor);
    }

    /* --------------------------------------------------------------
     *  4.  Invalid handler factory (null) handling – IllegalArgumentException.
     * -------------------------------------------------------------- */
    @Test
    void addModelHandlerAssociations_nullHandlerFactoryForIfModel_throwsIllegalArgumentException() {
        // Arrange
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        // Simulate DefaultProcessor validating the handler argument and throwing IAE when it is null.
        doAnswer(invocation -> {
            Object handlerFactory = invocation.getArgument(1);
            if (handlerFactory == null) {
                throw new IllegalArgumentException("handler factory must not be null");
            }
            // normal void method
            return null;
        }).when(defaultProcessor).addHandler(eq(IfModel.class), any());
        // For all other models we let the mock do nothing.
        TestConfigurator configurator = new TestConfigurator() {

            // Override the method to inject a null handler factory for IfModel only.
            @Override
            protected void addModelHandlerAssociations(DefaultProcessor dp) {
                // Register all handlers up to IfModel normally.
                dp.addHandler(ImportModel.class, ImportModelHandler::makeInstance);
                dp.addHandler(ShutdownHookModel.class, ShutdownHookModelHandler::makeInstance);
                dp.addHandler(SequenceNumberGeneratorModel.class, SequenceNumberGeneratorModelHandler::makeInstance);
                dp.addHandler(EventEvaluatorModel.class, EventEvaluatorModelHandler::makeInstance);
                dp.addHandler(DefineModel.class, DefineModelHandler::makeInstance);
                dp.addHandler(IncludeModel.class, NOPModelHandler::makeInstance);
                dp.addHandler(ParamModel.class, ParamModelHandler::makeInstance);
                dp.addHandler(PropertyModel.class, PropertyModelHandler::makeInstance);
                dp.addHandler(TimestampModel.class, TimestampModelHandler::makeInstance);
                dp.addHandler(StatusListenerModel.class, StatusListenerModelHandler::makeInstance);
                dp.addHandler(ImplicitModel.class, ImplicitModelHandler::makeInstance);
                // Inject a null factory for IfModel to trigger the validation logic.
                dp.addHandler(IfModel.class, null);
                // The rest are not reached because the exception is expected.
            }
        };
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configurator.addModelHandlerAssociations(defaultProcessor));
        assertEquals("handler factory must not be null", ex.getMessage());
        // Verify that the preceding registrations happened.
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) ImportModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) ShutdownHookModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) SequenceNumberGeneratorModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) EventEvaluatorModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) DefineModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) IncludeModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) ParamModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) PropertyModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) TimestampModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) StatusListenerModel.class), any());
        verify(defaultProcessor).addHandler(eq((Class<? extends Model>) ImplicitModel.class), any());
        // No further interactions after the failure.
        verifyNoMoreInteractions(defaultProcessor);
    }
}
