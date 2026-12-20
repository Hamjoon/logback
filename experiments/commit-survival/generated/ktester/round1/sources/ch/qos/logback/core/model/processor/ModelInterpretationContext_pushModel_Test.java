import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Stack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_pushModel_Test {

    /**
     * The object under test.
     */
//     private ModelInterpretationContext mic;

    /**
     * A mocked Logback context – required by the MIC constructor.
     */
    @Mock
    private Context mockContext;

    /**
     * A generic mocked model used in the tests.
     */
    @Mock
    private Model mockModel1;

    @Mock
    private Model mockModel2;

    class LocalExplodingStack<E> extends Stack<E> {

        @Override
        public E push(E item) {
            throw new RuntimeException("boom!");
        }
    }

    /**
     * Helper stack that throws on {@code push}. Used in one of the tests.
     */
    @SuppressWarnings("serial")
    class ExplodingStack<E> extends Stack<E> {

        @Override
        public E push(E item) {
            throw new RuntimeException("boom!");
        }
    }

    /**
     * Simple concrete implementation of {@link Model} used for the
     * non‑mocked test scenarios. The class only stores a name so that
     * assertions can be more readable.
     */
//     private static final class TestModel implements Model {

        private final String name;

        TestModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "TestModel{" + name + '}';
        }
    }

//     class LocalExplodingStack<E> extends Stack<E> {

        @Override
        public E push(E item) {
            throw new RuntimeException("boom!");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor we want to test needs a Context instance.
//         mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        mic = null;
    }

    /**
     * The production class does not expose the size of {@code modelStack}.
     * Adding a package‑private accessor here keeps the test focused on public
     * behaviour while still allowing an inexpensive size check.
     */
//     private static int getModelStackSize(ModelInterpretationContext mic) {
//         return getModelStackSize(mic);
//     }

    // Expose the helper as an instance method for readability in assertions.
    private int getModelStackSize() {
        return getModelStackSize(mic);
    }

    @Test
    @DisplayName("pushModel adds the model to the top of the model stack")
    void pushModelAddsModelToStack() {
        TestModel first = new TestModel("first");
        mic.pushModel(first);
        assertFalse(mic.isModelStackEmpty(), "Model stack should not be empty after a push");
        assertSame(first, mic.peekModel(), "peekModel should return the model that was just pushed");
        assertEquals(1, getModelStackSize(), "Stack size should be exactly one after a single push");
        assertNull(mic.getTopModel(), "getTopModel should remain unchanged (null) after pushModel");
    }

    @Test
    @DisplayName("pushModel respects LIFO order when multiple models are pushed")
    void pushModelMaintainsLifoOrder() {
        mic.pushModel(mockModel1);
        mic.pushModel(mockModel2);
        assertSame(mockModel2, mic.peekModel(), "peekModel should return the most recently pushed model");
        Model poppedFirst = mic.popModel();
        Model poppedSecond = mic.popModel();
        assertSame(mockModel2, poppedFirst, "First pop should return the last model that was pushed");
        assertSame(mockModel1, poppedSecond, "Second pop should return the first model that was pushed");
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after popping all pushed models");
    }

    @Test
    @DisplayName("pushModel accepts a null reference")
    void pushModelAcceptsNull() {
        mic.pushModel(null);
        assertFalse(mic.isModelStackEmpty(), "Stack must contain an entry even if the pushed model is null");
        assertNull(mic.peekModel(), "peekModel should return null when a null model was pushed");
        assertEquals(1, getModelStackSize(), "Stack size should be one after pushing null");
    }

    @Test
    @DisplayName("pushModel maintains LIFO order for two distinct models")
    void pushModelLifoWithTwoModels() {
        TestModel first = new TestModel("first");
        TestModel second = new TestModel("second");
        mic.pushModel(first);
        mic.pushModel(second);
        assertSame(second, mic.peekModel(), "peekModel must return the most recently pushed model");
        Model popped1 = mic.popModel();
        Model popped2 = mic.popModel();
        assertSame(second, popped1, "First pop should return the second model");
        assertSame(first, popped2, "Second pop should return the first model");
        assertTrue(mic.isModelStackEmpty(), "Stack must be empty after both pops");
    }

    @Test
    @DisplayName("pushModel with the same instance twice creates two stack entries")
    void pushModelSameInstanceTwice() {
        TestModel model = new TestModel("alpha");
        mic.pushModel(model);
        mic.pushModel(model);
        assertSame(model, mic.peekModel(), "peekModel should return the instance that was pushed last");
        assertEquals(2, getModelStackSize(), "Stack size must be two after pushing the same instance twice");
        assertSame(model, mic.popModel(), "First pop should return the instance");
        assertSame(model, mic.popModel(), "Second pop should also return the same instance");
        assertTrue(mic.isModelStackEmpty(), "Stack must be empty after the two pops");
    }

    @Test
    @DisplayName("pushModel after a null entry preserves ordering")
    void pushModelNullThenNonNull() {
        TestModel beta = new TestModel("beta");
        mic.pushModel(null);
        mic.pushModel(beta);
        assertSame(beta, mic.peekModel(), "peekModel must return the non‑null model after it is pushed");
        assertEquals(2, getModelStackSize(), "Stack size should be two (null + beta)");
        assertSame(beta, mic.popModel(), "First pop should return the non‑null model");
        assertNull(mic.popModel(), "Second pop should return the previously pushed null");
        assertTrue(mic.isModelStackEmpty(), "Stack must be empty after both pops");
    }

    @Test
    @DisplayName("pushModel does not affect the objectStack")
    void pushModelLeavesObjectStackUntouched() {
        String someString = "someStringObject";
        mic.pushObject(someString);
        TestModel gamma = new TestModel("gamma");
        mic.pushModel(gamma);
        assertFalse(mic.isObjectStackEmpty(), "objectStack must not be empty after pushObject");
        assertEquals(someString, mic.peekObject(), "peekObject must still return the object pushed before pushModel");
        assertSame(gamma, mic.peekModel(), "peekModel must return the model pushed after the object");
    }

    @Test
    @DisplayName("pushModel does not modify an explicitly set topModel")
    void pushModelDoesNotChangeTopModel() {
        TestModel top = new TestModel("top");
        mic.setTopModel(top);
        TestModel delta = new TestModel("delta");
        mic.pushModel(delta);
        assertSame(top, mic.getTopModel(), "getTopModel must remain unchanged after pushModel");
        assertSame(delta, mic.peekModel(), "peekModel must return the model that was just pushed");
        assertFalse(mic.isModelStackEmpty(), "Model stack must not be empty after pushModel");
    }

//     @Test
//     @DisplayName("pushModel throws NPE when internal modelStack is null")
//     void pushModelFailsWhenModelStackIsNull() throws Exception {
//         Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
//         f.setAccessible(true);
//         f.set(mic, null);
//         TestModel any = new TestModel("any");
//         assertThrows(NullPointerException.class, () -> mic.pushModel(any), "pushModel should throw NPE when modelStack is null");
//     }

//     @Test
//     @DisplayName("pushModel propagates RuntimeException from overridden Stack")
//     void pushModelPropagatesExceptionFromStack() throws Exception {
//         class LocalExplodingStack<E> extends Stack<E> {
// 
//             @Override
//             public E push(E item) {
//                 throw new RuntimeException("boom!");
//             }
//         }
//         Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
//         f.setAccessible(true);
//         f.set(mic, new LocalExplodingStack<>());
//         TestModel any = new TestModel("any");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mic.pushModel(any), "pushModel must let RuntimeException from the underlying stack propagate");
//         assertEquals("boom!", ex.getMessage(), "Exception message should match the one thrown by the custom stack");
//     }

    @Test
    @DisplayName("pushModel accepts null even when the stack is properly initialised")
    void pushModelNullWhenStackIsFine() {
        assertDoesNotThrow(() -> mic.pushModel(null), "pushModel should not throw when pushing null on a healthy stack");
        assertFalse(mic.isModelStackEmpty(), "Stack must contain the null entry after the call");
        assertNull(mic.peekModel(), "peekModel must return null after pushing null");
    }
}