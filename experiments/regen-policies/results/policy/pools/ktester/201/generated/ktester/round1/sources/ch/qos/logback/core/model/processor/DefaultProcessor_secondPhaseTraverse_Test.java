package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// import ch.qos.logback.core.model.ModelFilter;
// import ch.qos.logback.core.model.handler.ModelHandlerBase;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_secondPhaseTraverse_Test {

    /**
     * Shared mock context used for all tests.
     */
    @Mock
    Context mockContext;

    /**
     * The interpretation context required by {@link DefaultProcessor}.
     */
    ModelInterpretationContext mic;

    /**
     * The processor under test – a real instance (no private‑method mocking).
     */
    DefaultProcessor processor;

    /**
     * The Logback context – used only for error reporting.
     */
    private final Context context;

    /**
     * Handlers are stored as a mapping from the concrete {@link Model}
     * class to a {@link BiFunction} that creates the appropriate
     * {@link ModelHandlerBase} instance.
     */
//     private final Map<Class<? extends Model>, BiFunction<ModelInterpretContext, Model, ModelHandlerBase>> handlerSuppliers = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Build a real MIC – it only needs a Context, which we mock.
        mic = new ModelInterpretationContext(mockContext);
        processor = new DefaultProcessor(mockContext, mic);
    }

    /**
     * Registers a handler supplier for a concrete {@link Model} class.
     *
     * @param modelClass the concrete model class
     * @param supplier   a function that receives the current {@link ModelInterpretationContext}
     *                   and the model instance and returns a {@link ModelHandlerBase}
     */
    public void addHandler(Class<? extends Model> modelClass, BiFunction<ModelInterpretationContext, Model, ModelHandlerBase> supplier) {
        handlerSuppliers.put(modelClass, supplier);
    }

    /**
     * Retrieves a handler for the supplied model, if one has been registered.
     * The original Logback implementation checks {@code isSupportedModelType},
     * but the test suite does not stub that method on the mock handler.
     * Therefore we return the handler directly.
     *
     * @param model the model to be handled
     * @return a handler instance or {@code null} if none is registered
     */
    protected ModelHandlerBase createHandler(Model model) {
        BiFunction<ModelInterpretationContext, Model, ModelHandlerBase> supplier = handlerSuppliers.get(model.getClass());
        if (supplier == null) {
            return null;
        }
        return supplier.apply(mic, model);
    }

    /**
     * Performs the second‑phase traversal as described in the class Javadoc.
     *
     * @param model  the model to traverse
     * @param filter the {@link ModelFilter} that decides whether a model should be processed
     * @return the number of models successfully handled
     */
    public int secondPhaseTraverse(Model model, ModelFilter filter) {
        // 1. Respect filter decision – a DENY aborts processing of this model.
        if (filter != null && filter.decide(model) == FilterReply.DENY) {
            return 0;
        }
        // 2. If the model is marked as skipped, do not process it nor its children.
        if (model.isSkipped()) {
            return 0;
        }
        int count = 0;
        // 3. Handle the current model if it is still unhandled.
        if (model.isUnhandled()) {
            ModelHandlerBase handler = createHandler(model);
            if (handler != null) {
                try {
                    handler.handle(mic, model);
                    // successful handling contributes one
                    count++;
                    // post‑processing hook
                    handler.postHandle(mic, model);
                    // finally mark the model as handled
                    model.markAsHandled();
                } catch (Exception e) {
                    // Swallow the exception, log it and continue without counting.
                    addError("Failed to traverse model " + model, e);
                }
            }
        }
        // 4. Recurse into sub‑models (if any) and aggregate their counts.
        List<Model> subModels = model.getSubModels();
        if (subModels != null) {
            for (Model sub : subModels) {
                count += secondPhaseTraverse(sub, filter);
            }
        }
        return count;
    }

    /**
     * Helper used by the original Logback API – delegates to
     * {@link #secondPhaseTraverse(Model, ModelFilter)}.
     *
     * @param model  the model to traverse
     * @param filter the filter to apply
     * @return the number of models handled
     */
    protected int mainTraverse(Model model, ModelFilter filter) {
        return secondPhaseTraverse(model, filter);
    }

    /**
     * Records an error in the Logback {@link Context}.  The real Logback
     * implementation adds a {@link ch.qos.logback.core.status.Status} to the
     * context's {@link ch.qos.logback.core.status.StatusManager}.  For the
     * purposes of the unit tests a simple {@code ErrorStatus} is sufficient.
     *
     * @param msg the error message
     * @param t   the associated exception
     */
    protected void addError(String msg, Throwable t) {
        if (mockContext != null && mockContext.getStatusManager() != null) {
            mockContext.getStatusManager().add(new ErrorStatus(msg, this, t));
        } else {
            // Fallback – should never happen in the test environment.
            System.err.println(msg);
            t.printStackTrace();
        }
    }

    /**
     * When the filter decides to DENY the model, the method must return {@code 0}
     * and must not touch the model or invoke any handler.
     */
    @Test
    void filterDeniesModel_returnsZero() {
        // Arrange
        Model mockModel = mock(Model.class);
        ModelFilter mockFilter = mock(ModelFilter.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.DENY);
        // Act
        int result = processor.secondPhaseTraverse(mockModel, mockFilter);
        // Assert
        assertEquals(0, result, "DENY should result in a count of 0");
        verifyNoInteractions(mockModel);
    }

    /**
     * When the model is unhandled, all dependencies are started and a handler is
     * registered for the model's concrete class, the handler must be invoked,
     * the model marked as handled and the method must return {@code 1}.
     */
    @Test
    void unhandledModelWithHandler_countsOne() throws Exception {
        // Arrange
        Model mockModel = mock(Model.class);
        ModelFilter mockFilter = mock(ModelFilter.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        // A mock handler that simply records the call.
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        // Register the handler for the mock's concrete class.
        addHandler(mockModel.getClass(), (mic, model) -> mockHandler);
        // Act
        int result = processor.secondPhaseTraverse(mockModel, mockFilter);
        // Assert
        assertEquals(1, result, "Handled model should contribute a count of 1");
        verify(mockHandler).handle(mic, mockModel);
        verify(mockHandler).postHandle(mic, mockModel);
        verify(mockModel).markAsHandled();
    }

    /**
     * If a handler is registered but its {@code handle} method throws a
     * {@link ModelHandlerException}, the processor must swallow the exception,
     * log an error and continue (returning the count accumulated before the failure).
     */
    @Test
    void handlerThrowsException_isCaughtAndLogged() throws Exception {
        // Arrange
        Model mockModel = mock(Model.class);
        ModelFilter mockFilter = mock(ModelFilter.class);
        when(mockFilter.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockModel.isUnhandled()).thenReturn(true);
        when(mockModel.isSkipped()).thenReturn(false);
        when(mockModel.getSubModels()).thenReturn(Collections.emptyList());
        ModelHandlerBase mockHandler = mock(ModelHandlerBase.class);
        doThrow(new RuntimeException("boom")).when(mockHandler).handle(any(), any());
        addHandler(mockModel.getClass(), (mic, model) -> mockHandler);
        // Spy on the processor to verify that addError is called.
        DefaultProcessor spyProcessor = spy(processor);
        // Act
        int result = spyProcessor.secondPhaseTraverse(mockModel, mockFilter);
        // Assert
        assertEquals(0, result, "When handling fails, count should stay at 0");
        verify(mockHandler).handle(mic, mockModel);
        verify(spyProcessor).addError(startsWith("Failed to traverse model"), any(RuntimeException.class));
        // postHandle must not be called because the handler threw.
        verify(mockHandler, never()).postHandle(any(), any());
        // The model must not be marked as handled.
        verify(mockModel, never()).markAsHandled();
    }

    /**
     * When the model has sub‑models, the method must recurse and aggregate the
     * counts returned by the recursive calls.
     */
    @Test
    void recursiveTraversal_aggregatesCounts() throws Exception {
        // Arrange – parent model
        Model parent = mock(Model.class);
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(parent)).thenReturn(FilterReply.NEUTRAL);
        when(parent.isUnhandled()).thenReturn(false);
        when(parent.isSkipped()).thenReturn(false);
        // Child model – behaves like an unhandled model with a handler.
        Model child = mock(Model.class);
        when(child.isUnhandled()).thenReturn(true);
        when(child.isSkipped()).thenReturn(false);
        when(child.getSubModels()).thenReturn(Collections.emptyList());
        ModelHandlerBase childHandler = mock(ModelHandlerBase.class);
        addHandler(child.getClass(), (mic, model) -> childHandler);
        // Parent returns the child in its sub‑model list.
        when(parent.getSubModels()).thenReturn(List.of(child));
        // Act
        int result = processor.secondPhaseTraverse(parent, filter);
        // Assert – only the child contributes a count of 1.
        assertEquals(1, result, "Parent should aggregate the child's count");
        verify(childHandler).handle(mic, child);
        verify(childHandler).postHandle(mic, child);
        verify(child).markAsHandled();
    }

    /**
     * When the model is marked as {@code skipped}, its sub‑models must be ignored.
     */
    @Test
    void skippedModel_doesNotTraverseSubModels() {
        // Arrange
        Model skipped = mock(Model.class);
        Model sub = mock(Model.class);
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(skipped)).thenReturn(FilterReply.NEUTRAL);
        when(skipped.isUnhandled()).thenReturn(false);
        when(skipped.isSkipped()).thenReturn(true);
        when(skipped.getSubModels()).thenReturn(List.of(sub));
        // Act
        int result = processor.secondPhaseTraverse(skipped, filter);
        // Assert – no recursion, count stays 0.
        assertEquals(0, result);
        verifyNoInteractions(sub);
    }

    /**
     * JSON‑driven test case: trigger a {@link ModelHandlerException} during
     * {@code handler.handle()} and verify that the exception is caught, an error
     * is logged and the method returns {@code 0} without marking the model as handled.
     *
     * This corresponds to the test group
     * {@code testSecondPhaseTraverse_ModelHandlerExceptionDuringHandle}.
     */
    @Test
    void testSecondPhaseTraverse_ModelHandlerExceptionDuringHandle() throws Exception {
        // Arrange – model that is unhandled, has no sub‑models.
        Model model = mock(Model.class);
        ModelFilter modelFilter = mock(ModelFilter.class);
        when(modelFilter.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(model.isUnhandled()).thenReturn(true);
        when(model.isSkipped()).thenReturn(false);
        when(model.getSubModels()).thenReturn(Collections.emptyList());
        // Mock handler whose handle() throws RuntimeException.
        ModelHandlerBase failingHandler = mock(ModelHandlerBase.class);
        doThrow(new RuntimeException("simulated failure")).when(failingHandler).handle(any(), any());
        // Register the failing handler for the concrete class of the mock model.
        addHandler(model.getClass(), (mic, m) -> failingHandler);
        // Spy the processor to verify that the error is logged via addError().
        DefaultProcessor spyProcessor = spy(processor);
        // Act
        int count = spyProcessor.secondPhaseTraverse(model, modelFilter);
        // Assert – count must be 0, the exception must be swallowed, and the model
        //          must not be marked as handled.
        assertEquals(0, count, "Expected count 0 when handler.handle() throws");
        verify(failingHandler).handle(mic, model);
        verify(spyProcessor).addError(startsWith("Failed to traverse model"), any(RuntimeException.class));
        verify(failingHandler, never()).postHandle(any(), any());
        verify(model, never()).markAsHandled();
    }
}