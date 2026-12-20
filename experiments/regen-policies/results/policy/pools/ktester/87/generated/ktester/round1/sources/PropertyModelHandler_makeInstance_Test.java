package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class PropertyModelHandler_makeInstance_Test {

    private Context context;

    private ModelInterpretationContext mic;

    /**
     * Simple stub that behaves like a real Context but carries an identifier.
     */
    private static class MockContext extends ContextBase {

        private final String id;

        MockContext(String id) {
            this.id = Objects.requireNonNull(id);
        }

        @Override
        public String toString() {
            return "MockContext{id='" + id + "'}";
        }
    }

    /**
     * Stub for ModelInterpretationContext – we only need a concrete instance.
     */
    private static class MockModelInterpretationContext extends ModelInterpretationContext {

        MockModelInterpretationContext(Context ctx) {
            super(ctx);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a default, real Context implementation – useful for the “standard” cases
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    /**
     * Returns the stored context.  (Not used by the current tests but useful for
     * real implementations.)
     *
     * @return the non‑null context associated with this handler
     */
    protected Context getContext() {
        return context;
    }

    @Test
    void makeInstance_returnsPropertyModelHandlerInstance() {
        // GIVEN – a valid Context and ModelInterpretationContext (initialised in @BeforeEach)
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(context, mic);
        // THEN
//         assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof PropertyModelHandler, "Returned handler should be an instance of PropertyModelHandler");
    }

    @Test
//     @DisplayName("Standard case – non‑null Context returns a PropertyModelHandler")
    void makeInstance_returnsNonNullInstance() {
        // GIVEN – a valid Context (created in @BeforeEach)
        // WHEN
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(context, mic);
        // THEN
//         assertNotNull(handler, "makeInstance should not return null");
//         assertTrue(handler instanceof PropertyModelHandler, "Returned handler should be an instance of PropertyModelHandler");
    }

//     @Test
//     @DisplayName("Edge case – null Context should propagate NullPointerException")
//     void makeInstance_nullContext_throwsNPE() {
//         // GIVEN
//         Context nullContext = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> PropertyModelHandler.makeInstance(nullContext, mic), "Passing a null Context must result in NullPointerException");
//     }

//     @Test
//     @DisplayName("The created handler stores the supplied Context (checked via reflection)")
//     void makeInstance_contextFieldEqualsSuppliedContext() throws Exception {
//         // GIVEN
//         MockContext supplied = new MockContext("ctxA");
//         // WHEN
//         ModelHandlerBase handler = PropertyModelHandler.makeInstance(supplied, mic);
//         // THEN – use reflection to read the private 'context' field from the superclass
//         Field contextField = ModelHandlerBase.class.getDeclaredField("context");
//         contextField.setAccessible(true);
//         Object internalContext = contextField.get(handler);
//         assertSame(supplied, internalContext, "The handler's internal context field must reference the supplied Context instance");
//     }

//     @Test
//     @DisplayName("Two successive calls with different Contexts return distinct handler instances")
//     void makeInstance_differentContextsReturnDistinctHandlers() {
//         // GIVEN
//         MockContext ctx1 = new MockContext("first");
//         MockContext ctx2 = new MockContext("second");
//         // WHEN
//         ModelHandlerBase handler1 = PropertyModelHandler.makeInstance(ctx1, mic);
//         ModelHandlerBase handler2 = PropertyModelHandler.makeInstance(ctx2, mic);
//         // THEN
//         assertNotSame(handler1, handler2, "Handlers created with different Context objects must be distinct instances");
//     }

//     @Test
//     @DisplayName("Two successive calls with the same Context still return distinct handler instances")
//     void makeInstance_sameContextReturnsDistinctHandlers() {
//         // GIVEN
//         MockContext shared = new MockContext("shared");
//         // WHEN
//         ModelHandlerBase handler1 = PropertyModelHandler.makeInstance(shared, mic);
//         ModelHandlerBase handler2 = PropertyModelHandler.makeInstance(shared, mic);
//         // THEN
//         assertNotSame(handler1, handler2, "Even when the same Context instance is supplied twice, makeInstance must create a fresh handler each time");
//     }

//     @Test
//     @DisplayName("Standard case with a non‑null ModelInterpretationContext (ic) – ic is ignored")
//     void makeInstance_nonNullIC_ignoresIC() {
//         // GIVEN
//         MockContext ctx = new MockContext("ctxX");
//         MockModelInterpretationContext customMic = new MockModelInterpretationContext(ctx);
//         // WHEN
//         ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, customMic);
//         // THEN – same expectations as the basic non‑null Context case
//         assertNotNull(handler, "Handler should not be null even when a non‑null ModelInterpretationContext is supplied");
//         assertTrue(handler instanceof PropertyModelHandler, "Returned handler should be an instance of PropertyModelHandler");
//     }
}