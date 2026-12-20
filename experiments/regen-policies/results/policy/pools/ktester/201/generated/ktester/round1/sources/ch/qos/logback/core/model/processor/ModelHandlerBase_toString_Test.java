import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(Lifecycle.PER_CLASS)
class ModelHandlerBase_toString_Test {

    @Mock
//     Context mockContext;

    private TestModelHandler handler;

    /* -------------------------------------------------------------
     * Helper concrete handler classes used in the test scenarios
     * ------------------------------------------------------------- */
//     class LocalHandler extends ModelHandlerBase {

//         LocalHandler(Context ctx) {
            super(ctx);
        }

//         @Override
//         protected Class<? extends Model> getSupportedModelClass() {
//             return Model.class;
//         }

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }

//         @Override
//         protected boolean isSupportedModelType(Model model) {
//             return true;
//         }

//         @Override
//         public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }
    }

//     private static class TestModelHandler extends ModelHandlerBase {

//         TestModelHandler(Context context) {
            super(context);
        }

//         @Override
//         protected Class<? extends Model> getSupportedModelClass() {
//             return Model.class;
//         }

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }

//         @Override
//         protected boolean isSupportedModelType(Model model) {
//             return true;
//         }

//         @Override
//         public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }
    }

//     private static class SimpleHandler extends ModelHandlerBase {

//         SimpleHandler(Context ctx) {
            super(ctx);
        }

//         @Override
//         protected Class<? extends Model> getSupportedModelClass() {
//             return Model.class;
//         }

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }

//         @Override
//         protected boolean isSupportedModelType(Model model) {
//             return true;
//         }

//         @Override
//         public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }
    }

    private static class ExtendedHandler extends SimpleHandler {

//         ExtendedHandler(Context ctx) {
            super(ctx);
        }
    }

//     private static class StaticNestedHandler extends ModelHandlerBase {

//         StaticNestedHandler(Context ctx) {
            super(ctx);
        }

//         @Override
//         protected Class<? extends Model> getSupportedModelClass() {
//             return Model.class;
//         }

//         @Override
//         public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }

//         @Override
//         protected boolean isSupportedModelType(Model model) {
//             return true;
//         }

//         @Override
//         public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         }
    }

    /**
     * Simple {@link Context} implementation used for the static scenarios.
     */
//     private static class MockContext implements Context {
    }

    @BeforeEach
    void setupBeforeEach() {
        handler = new TestModelHandler(mockContext);
    }

//     Stream<Arguments> toStringScenarios() {
//         return Stream.of(// Simple concrete handler
//         Arguments.of((Supplier<ModelHandlerBase>) () -> new SimpleHandler(new MockContext()), SimpleHandler.class.getName(), "SimpleHandler"), // Extended handler (inherits from SimpleHandler)
//         Arguments.of((Supplier<ModelHandlerBase>) () -> new ExtendedHandler(new MockContext()), ExtendedHandler.class.getName(), "ExtendedHandler"), // Static nested handler
//         Arguments.of((Supplier<ModelHandlerBase>) () -> new StaticNestedHandler(new MockContext()), StaticNestedHandler.class.getName(), "StaticNestedHandler"), // Anonymous subclass – we cannot know the name ahead of time,
//         // so we pass null and let the test compute it from the instance.
//         Arguments.of((Supplier<ModelHandlerBase>) () -> new ModelHandlerBase(new MockContext()) {
// 
//             @Override
//             protected Class<? extends Model> getSupportedModelClass() {
//                 return Model.class;
//             }
// 
//             @Override
//             public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//             }
// 
//             @Override
//             protected boolean isSupportedModelType(Model model) {
//                 return true;
//             }
// 
//             @Override
//             public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//             }
//         }, null, "AnonymousHandler"));
//     }

//     @Test
//     void toString_ShouldReturnFullyQualifiedClassName() {
//         ModelHandlerBase handler = creator.get();
//         String expected = (expectedClassName != null) ? expectedClassName : handler.getClass().getName();
//         String firstCall = handler.toString();
//         String secondCall = handler.toString();
//         assertEquals(expected, firstCall, "toString() must return the fully‑qualified name of the concrete class");
//         assertEquals(firstCall, secondCall, "Repeated calls to toString() should return the same value (idempotent)");
//     }
}