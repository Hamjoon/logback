package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.InsertFromJNDIModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_makeInstance_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

    /**
     * Supplies the arguments for {@link #makeInstance_validScenarios}.
     * Uses the {@code mockContext} created by Mockito.
     */
    Stream<Arguments> validScenarioProvider() {
        // First argument set: both parameters non‑null
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // Second argument set: ic is null (the method should ignore it)
        return Stream.of(arguments(mockContext, mic), arguments(mockContext, null));
    }

    @Test
    void makeInstance_returnsNonNullInsertFromJNDIModelHandler() {
        // GIVEN
        // mockContext is already created by Mockito
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mic);
        // THEN
        assertNotNull(handler, "The factory method should not return null");
        assertTrue(handler instanceof InsertFromJNDIModelHandler, "The returned instance should be of type InsertFromJNDIModelHandler");
    }

    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> {
            InsertFromJNDIModelHandler.makeInstance(null, mic);
        }, "Passing a null Context should result in NullPointerException");
    }

    @Test
    void makeInstance_ignoresModelInterpretationContextParameter() {
        // GIVEN
        ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
        ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
        // mic2 could be configured differently, but for this test we only need two distinct objects
        assertNotSame(mic1, mic2, "Test precondition: mic1 and mic2 must be different objects");
        // WHEN
        ModelHandlerBase handler1 = InsertFromJNDIModelHandler.makeInstance(mockContext, mic1);
        ModelHandlerBase handler2 = InsertFromJNDIModelHandler.makeInstance(mockContext, mic2);
        // THEN
        assertNotNull(handler1);
        assertNotNull(handler2);
        // Both calls should produce a fresh instance; they are not required to be the same object.
        assertNotSame(handler1, handler2, "Each call should create a new handler instance");
    }

    /**
     * Parameterised test that covers the two valid input combinations described
     * in the JSON test specification:
     * <ul>
     *   <li>both {@code Context} and {@code ModelInterpretationContext} are non‑null</li>
     *   <li>{@code Context} is non‑null while {@code ModelInterpretationContext} is {@code null}</li>
     * </ul>
     * The method must return a non‑null {@link InsertFromJNDIModelHandler}
     * that retains the supplied {@code Context} instance.
     */
    @ParameterizedTest(name = "makeInstance valid – ic is {1}")
    @MethodSource("validScenarioProvider")
    void makeInstance_validScenarios(Context context, ModelInterpretationContext ic) throws Exception {
        // WHEN
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(context, ic);
        // THEN – basic sanity checks
        assertNotNull(handler, "Factory method must not return null");
        assertTrue(handler instanceof InsertFromJNDIModelHandler, "Returned instance should be of type InsertFromJNDIModelHandler");
        // THEN – verify that the handler kept the supplied Context
        // The field is declared in the superclass ModelHandlerBase.
        Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object injectedContext = ctxField.get(handler);
        assertSame(context, injectedContext, "InsertFromJNDIModelHandler should retain the Context object supplied to makeInstance");
    }

    /**
     * Verifies that passing a {@code null} {@code Context} results in a
     * {@link NullPointerException}. The {@code ModelInterpretationContext}
     * argument is irrelevant for this case.
     */
    @Test
    void makeInstance_nullContext_throwsNullPointerException() {
        // GIVEN
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InsertFromJNDIModelHandler.makeInstance(null, mic), "Passing a null Context should cause NullPointerException");
    }
}
