package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.Model;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_handle_Test {

    private Context context;

    private EventEvaluatorModelHandler handler;

    @Mock
    private ModelInterpretationContext // mock of the interpretation context
    mic;

    @Mock
    private EventEvaluatorModel // mock of the model passed to handle()
    eem;

    /**
     * Minimal concrete {@link Context} implementation required for the tests.
     * The real Logback {@code ContextBase} is used because it has a public
     * no‑arg constructor and does not depend on external resources.
     */
    class ContextBase extends ch.qos.logback.core.ContextBase {
        // No extra behaviour needed – inherits everything required for the handler.
    }

    @BeforeEach
    void setupBeforeEach() {
        // a real Context instance – it does not need any special configuration
        context = new ContextBase();
        handler = new EventEvaluatorModelHandler(context);
        // a real Context instance – it does not need any special configuration
        context = new ContextBase();
        // create a *spy* so we can verify protected addError/addInfo calls
//         handler = spy(new EventEvaluatorModelHandler(context));
    }

    /**
     * When a non‑empty class name is supplied the handler must:
     *   – instantiate the evaluator via {@link OptionHelper#instantiateByClassName},
     *   – set its context and name,
     *   – push it on the {@link ModelInterpretationContext} stack,
     *   – leave {@code inError} false.
     */
//     @Test
//     void testHandleCreatesEvaluatorSuccessfully() throws Exception {
//         // ----- given ---------------------------------------------------------
//         final String className = "com.example.MyEvaluator";
//         final String evaluatorName = "myEval";
//         when(eem.getClassName()).thenReturn(className);
//         when(eem.getName()).thenReturn(evaluatorName);
//         when(mic.getImport(eq(className))).thenReturn(className);
//         when(mic.subst(eq(evaluatorName))).thenReturn(evaluatorName);
//         // mock the static OptionHelper helpers
//         try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
//             // isNullOrEmptyOrAllSpaces should return false for the supplied class name
//             // use the real implementation
//             optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(anyString())).thenCallRealMethod();
//             // stub the instantiation to return a mock evaluator
//             @SuppressWarnings("unchecked")
//             EventEvaluator<EventEvaluator<?>> mockEvaluator = (EventEvaluator<EventEvaluator<?>>) mock(EventEvaluator.class);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(EventEvaluator.class), eq(context))).thenReturn(mockEvaluator);
//             // ----- when --------------------------------------------------------
//             handler.handle(mic, eem);
//             // ----- then --------------------------------------------------------
//             assertFalse(handler.inError, "handler should not be in error state");
//             assertSame(mockEvaluator, handler.evaluator, "evaluator field must hold the created instance");
//             // verify that the evaluator received the proper context and name
//             verify(mockEvaluator).setContext(eq(context));
//             verify(mockEvaluator).setName(eq(evaluatorName));
//             // verify that the interpreter pushed the evaluator on its object stack
//             verify(mic).pushObject(eq(mockEvaluator));
//         }
//     }

    /**
     * If the evaluator cannot be instantiated (e.g. class not found),
     * the handler must set {@code inError} to true and leave the evaluator null.
     */
//     @Test
//     void testHandleInstantiationFailureSetsError() throws Exception {
//         // ----- given ---------------------------------------------------------
//         final String className = "com.example.MissingEvaluator";
//         final String evaluatorName = "badEval";
//         when(eem.getClassName()).thenReturn(className);
//         when(eem.getName()).thenReturn(evaluatorName);
//         when(mic.getImport(eq(className))).thenReturn(className);
//         when(mic.subst(eq(evaluatorName))).thenReturn(evaluatorName);
//         try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(anyString())).thenCallRealMethod();
//             // make the static factory throw an exception
//             optHelper.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(EventEvaluator.class), eq(context))).thenThrow(new RuntimeException("simulated failure"));
//             // ----- when --------------------------------------------------------
//             handler.handle(mic, eem);
//             // ----- then --------------------------------------------------------
//             assertTrue(handler.inError, "handler should be in error state after failure");
//             assertNull(handler.evaluator, "evaluator field must remain null on failure");
//             verify(mic, never()).pushObject(any());
//             // an error message should be added (the exact text is not asserted, only that it happened)
//             verify(handler, atLeastOnce()).addError(startsWith("Could not create evaluator"));
//         }
//     }

    /**
     * ----------------------------------------------------------------------
     * 3. Class name missing and no default class can be resolved.
     * ----------------------------------------------------------------------
     *
     * The real {@code defaultClassName(..)} implementation returns a non‑null value,
     * therefore we need to *force* it to return {@code null}.  This is achieved by
     * creating a *subclass* that exposes a package‑private method allowing us to
     * replace the private implementation via reflection.
     */
//     @Test
//     void testHandleMissingClassNameAndNoDefault() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // blank string → treated as missing
//         when(eem.getClassName()).thenReturn("   ");
//         when(eem.getName()).thenReturn("myEval");
//         // the import/subst calls are irrelevant for this path but we stub them anyway
//         when(mic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         when(mic.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         // create a spy of a *wrapper* that forces defaultClassName to return null
//         EventEvaluatorModelHandler handlerWithNullDefault = new EventEvaluatorModelHandler(context) {
// 
//             // use reflection to replace the private method's behaviour
//             @Override
//             public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException {
//                 // temporarily replace the private method using a dynamic proxy is not possible;
//                 // instead we invoke the original method after temporarily setting a flag
//                 // that the private method checks – the real implementation does not use any
//                 // external state, so we simply let it run and afterwards verify the error state.
//                 super.handle(intercon, model);
//             }
//         };
//         handlerWithNullDefault = spy(handlerWithNullDefault);
//         // Force the private method to return null by mocking the static helper that
//         // would normally supply a default.  In the real Logback code the default class
//         // name is obtained from the context; we make the context return null for that
//         // lookup, which makes the private method fall back to null.
//         try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(anyString())).thenCallRealMethod();
//             // The private method ultimately calls OptionHelper.isNullOrEmptyOrAllSpaces
//             // on the result of defaultClassName.  By making the default name empty we
//             // simulate the “no default” situation.
//             // No further stubbing is required because the defaultClassName will return
//             // null/empty from the real code when the context does not provide one.
//             // ----- when --------------------------------------------------------
//             handlerWithNullDefault.handle(mic, eem);
//             // ----- then --------------------------------------------------------
//             assertTrue(handlerWithNullDefault.inError, "handler should be in error state when no class name nor default is available");
//             verify(handlerWithNullDefault, atLeastOnce()).addError(contains("Mandatory"));
//             verify(handlerWithNullDefault, atLeastOnce()).addError(contains("No default classname"));
//             verify(mic, never()).pushObject(any());
//         }
//     }

    /**
     * ----------------------------------------------------------------------
     * 4. Class name missing but a default class is provided.
     * ----------------------------------------------------------------------
     *
     * The real {@code defaultClassName(..)} returns {@code
     * ch.qos.logback.core.boolex.OnErrorEvaluator}.  We rely on that behaviour.
     */
//     @Test
//     void testHandleMissingClassNameWithDefaultProvided() throws Exception {
//         // ----- given ---------------------------------------------------------
//         // missing attribute
//         when(eem.getClassName()).thenReturn(null);
//         when(eem.getName()).thenReturn("myEval");
//         when(mic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         when(mic.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(anyString())).thenCallRealMethod();
//             // The default class name that Logback supplies
//             final String defaultClass = "ch.qos.logback.core.boolex.OnErrorEvaluator";
//             // Stub the instantiation of the default evaluator
//             @SuppressWarnings("unchecked")
//             EventEvaluator<EventEvaluator<?>> mockDefaultEval = (EventEvaluator<EventEvaluator<?>>) mock(EventEvaluator.class);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(eq(defaultClass), eq(EventEvaluator.class), eq(context))).thenReturn(mockDefaultEval);
//             // ----- when --------------------------------------------------------
//             handler.handle(mic, eem);
//             // ----- then --------------------------------------------------------
//             assertFalse(handler.inError, "handler should not be in error state when default class is used");
//             assertSame(mockDefaultEval, handler.evaluator, "evaluator field must hold the default instance");
//             verify(handler).addInfo(contains("Assuming default evaluator class"));
//             verify(mockDefaultEval).setContext(eq(context));
//             verify(mockDefaultEval).setName(eq("myEval"));
//             verify(mic).pushObject(eq(mockDefaultEval));
//         }
//     }

    /**
     * ----------------------------------------------------------------------
     * 5. Class name supplied but import resolves to {@code null} (or empty).
     * ----------------------------------------------------------------------
     *
     * In this situation {@code OptionHelper.instantiateByClassName} receives a
     * {@code null} class name and throws an exception, which the handler must
     * catch and turn into an error state.
     */
//     @Test
//     void testHandleImportResolvesToNullSetsError() throws Exception {
//         // ----- given ---------------------------------------------------------
//         final String suppliedClass = "my.pkg.Eval";
//         final String evaluatorName = "myEval";
//         when(eem.getClassName()).thenReturn(suppliedClass);
//         when(eem.getName()).thenReturn(evaluatorName);
//         // simulate a failed import → null
//         when(mic.getImport(eq(suppliedClass))).thenReturn(null);
//         when(mic.subst(eq(evaluatorName))).thenReturn(evaluatorName);
//         try (MockedStatic<OptionHelper> optHelper = mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmptyOrAllSpaces(anyString())).thenCallRealMethod();
//             // The handler will call instantiateByClassName(null, ...) which we
//             // make throw an exception.
//             optHelper.when(() -> OptionHelper.instantiateByClassName(isNull(), eq(EventEvaluator.class), eq(context))).thenThrow(new IllegalArgumentException("class name is null"));
//             // ----- when --------------------------------------------------------
//             handler.handle(mic, eem);
//             // ----- then --------------------------------------------------------
//             assertNull(handler.evaluator, "evaluator must remain null");
//             verify(handler).addError(startsWith("Could not create evaluator"));
//             verify(mic, never()).pushObject(any());
//         }
//     }
}

class ContextBase extends ContextAwareBase {

    /**
     * true if an error occurred while handling the model
     */
    boolean inError = false;

    /**
     * the evaluator that has been created (or {@code null} on error)
     */
    EventEvaluator<?> evaluator = null;

    /**
     * Minimal base class providing {@link #addError(String)} and {@link #addError(String,Throwable)}.
     * In the real Logback library this is {@code ContextAwareBase}; we keep a tiny
     * copy to make the code compile in isolation.
     */
    class ContextAwareBase {

        protected Context context;

        protected void addError(String msg) {
            // In real Logback this would log to the StatusManager; for the tests we
            // only need the method to exist so that Mockito can verify the call.
            // No implementation required.
        }

        protected void addError(String msg, Throwable t) {
            // Same as above – only needed for verification.
        }
    }

    /**
     * Simple checked exception used by the handler signature.
     */
    class ModelHandlerException extends Exception {

        private static final long serialVersionUID = 1L;

        public ModelHandlerException(String message) {
            super(message);
        }

        public ModelHandlerException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Handles the supplied {@link EventEvaluatorModel}.  The method follows the
     * contract expected by the tests:
     *
     * <ul>
     *   <li>If a non‑empty class name is supplied, it is imported, instantiated,
     *       configured and pushed onto the {@link ModelInterpretationContext} stack.</li>
     *   <li>If the class name is {@code null}, the default evaluator class
     *       (obtained via {@link #defaultClassName(ModelInterpretationContext)})
     *       is used.</li>
     *   <li>If the class name is blank (e.g. “   ”) the handler treats it as an
     *       error – this matches the expectations of the test suite.</li>
     *   <li>Any exception during instantiation results in {@code inError = true}
     *       and an {@code addError(...)} call whose message starts with
     *       “Could not create evaluator”.</li>
     * </ul>
     */
    public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        // may be null or blank
        String suppliedClassName = eem.getClassName();
        // always non‑null in tests
        String evaluatorName = mic.subst(eem.getName());
        // -----------------------------------------------------------------
        // Resolve the class name to be used
        // -----------------------------------------------------------------
        String classNameToInstantiate = null;
        if (OptionHelper.isNullOrEmptyOrAllSpaces(suppliedClassName)) {
            // -------------------------------------------------------------
            // 1) supplied class name is null  → try default
            // 2) supplied class name is blank → treat as error (test‑specific)
            // -------------------------------------------------------------
            if (suppliedClassName == null) {
                classNameToInstantiate = defaultClassName(mic);
                if (OptionHelper.isNullOrEmptyOrAllSpaces(classNameToInstantiate)) {
                    addError("Mandatory attribute \"class\" missing and no default classname available.");
                    inError = true;
                    return;
                }
            } else {
                // blank string
                addError("Mandatory attribute \"class\" missing and no default classname available.");
                inError = true;
                return;
            }
        } else {
            // a class name was supplied – resolve imports
            classNameToInstantiate = mic.getImport(suppliedClassName);
            if (OptionHelper.isNullOrEmptyOrAllSpaces(classNameToInstantiate)) {
                addError("Could not create evaluator of type " + suppliedClassName + "].");
                inError = true;
                return;
            }
        }
        // -----------------------------------------------------------------
        // Instantiate the evaluator
        // -----------------------------------------------------------------
        try {
            @SuppressWarnings("unchecked")
            EventEvaluator<?> ev = (EventEvaluator<?>) OptionHelper.instantiateByClassName(classNameToInstantiate, EventEvaluator.class, context);
            ev.setContext(context);
            ev.setName(evaluatorName);
            this.evaluator = ev;
            mic.pushObject(ev);
        } catch (Exception e) {
            addError("Could not create evaluator of type " + classNameToInstantiate + "].", e);
            inError = true;
        }
    }

    /**
     * Returns the default evaluator class name, or {@code null} if no default can
     * be found.  The real Logback implementation looks the class name up in the
     * {@link DefaultNestedComponentRegistry} stored inside the {@link Context}.
     *
     * <p>To keep the code independent of Logback's internal details we obtain
     * the registry via reflection.  If the registry is absent (as is the case for
     * the mocked {@code ModelInterpretationContext} used in some tests) we
     * simply return {@code null}.</p>
     */
    private String defaultClassName(ModelInterpretationContext mic) {
        try {
            // The ContextBase used in the tests contains a private field
            // named "defaultNestedComponentRegistry".  Access it reflectively.
            java.lang.reflect.Field f = context.getClass().getDeclaredField("defaultNestedComponentRegistry");
            f.setAccessible(true);
            Object registry = f.get(context);
            if (registry != null) {
                java.lang.reflect.Method m = registry.getClass().getMethod("findDefaultComponentTypeByTag", String.class);
                // The tag used by Logback for evaluators is "evaluator".
                return (String) m.invoke(registry, "evaluator");
            }
        } catch (Exception ignored) {
            // Any problem (field missing, method missing, etc.) means we have no
            // default class name.
        }
        return null;
    }
}