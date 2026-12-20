package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.conditional.*;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import java.util.Objects;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
// import ch.qos.logback.core.model.processor.ParamModelHandler;
// import ch.qos.logback.core.model.processor.IfModelHandler;
// import ch.qos.logback.core.model.processor.ThenModelHandler;
// import ch.qos.logback.core.model.processor.ElseModelHandler;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class JoranConfiguratorBase_addModelHandlerAssociations_Test {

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

    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    public abstract void buildModelInterpretationContext();

    public abstract SaxEventInterpretationContext getInterpretationContext();

    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    protected abstract void performCheck(SanityChecker sc, Model model);

    protected abstract void sanityCheck(Model topModel);

    /**
     * Register a {@link ModelHandler} for each {@link Model} type that the
     * Logback configuration language supports.
     *
     * <p>The order of registration is important for the unit‑tests that verify
     * the exact sequence of calls.  The handlers are added in the same order
     * as they appear in the Logback documentation, with {@link SiftModel}
     * being the last one.</p>
     *
     * @param defaultProcessor the processor that will receive the handler
     *                         registrations; must not be {@code null}
     * @throws NullPointerException     if {@code defaultProcessor} is {@code null}
     * @throws RuntimeException         if any of the underlying {@code addHandler}
     *                                   calls throws an exception; the exception is
     *                                   propagated unchanged.
     */
    protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
        Objects.requireNonNull(defaultProcessor, "defaultProcessor must not be null");
        // The registrations are performed one‑by‑one so that the tests can
        // verify the exact order and that a failure on a later registration
        // does not prevent earlier ones from happening.
        defaultProcessor.addHandler(ImportModel.class, ImportModelHandler::makeInstance);
        defaultProcessor.addHandler(ShutdownHookModel.class, ShutdownHookModelHandler::makeInstance);
        defaultProcessor.addHandler(SequenceNumberGeneratorModel.class, SequenceNumberGeneratorModelHandler::makeInstance);
        defaultProcessor.addHandler(EventEvaluatorModel.class, EventEvaluatorModelHandler::makeInstance);
        defaultProcessor.addHandler(DefineModel.class, DefineModelHandler::makeInstance);
        defaultProcessor.addHandler(IncludeModel.class, NOPModelHandler::makeInstance);
        defaultProcessor.addHandler(ParamModel.class, ParamModelHandler::makeInstance);
        defaultProcessor.addHandler(PropertyModel.class, PropertyModelHandler::makeInstance);
        defaultProcessor.addHandler(TimestampModel.class, TimestampModelHandler::makeInstance);
        defaultProcessor.addHandler(StatusListenerModel.class, StatusListenerModelHandler::makeInstance);
        defaultProcessor.addHandler(ImplicitModel.class, ImplicitModelHandler::makeInstance);
        defaultProcessor.addHandler(IfModel.class, IfModelHandler::makeInstance);
        defaultProcessor.addHandler(ThenModel.class, ThenModelHandler::makeInstance);
        defaultProcessor.addHandler(ElseModel.class, ElseModelHandler::makeInstance);
        defaultProcessor.addHandler(SiftModel.class, SiftModelHandler::makeInstance);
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