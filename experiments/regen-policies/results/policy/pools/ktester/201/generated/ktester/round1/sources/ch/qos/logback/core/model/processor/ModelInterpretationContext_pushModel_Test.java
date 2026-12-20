package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.IntStream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_pushModel_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    /* --------------------------------------------------------------
     * Helper model implementations used in the tests
     * -------------------------------------------------------------- */
    private static class SimpleModel extends Model {

        final String name;

        SimpleModel(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "SimpleModel(" + name + ')';
        }
    }

    private static class ComplexModel extends Model {

        final String name;

        final int value;

        ComplexModel(String name, int value) {
            this.name = name;
            this.value = value;
        }

        @Override
        public String toString() {
            return "ComplexModel(" + name + ',' + value + ')';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
        // Ensure the stacks start empty (sanity check)
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty before each test");
        assertTrue(mic.isObjectStackEmpty(), "Object stack should be empty before each test");
    }

    /**
     * Reflectively obtains the current size of the private `modelStack`.
     */
    private int getModelStackSize() {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Stack<Model> stack = (Stack<Model>) f.get(mic);
            return stack.size();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets the private `modelStack` field to {@code null} to provoke an NPE.
     */
    private void nullifyModelStack() {
        try {
            Field f = ModelInterpretationContext.class.getDeclaredField("modelStack");
            f.setAccessible(true);
            f.set(mic, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void pushModel_placesModelOnTopOfModelStack() {
        // GIVEN
        Model model = mock(Model.class);
        // WHEN
        mic.pushModel(model);
        // THEN
        assertFalse(mic.isModelStackEmpty(), "Model stack should not be empty after push");
        assertSame(model, mic.peekModel(), "The model on top of the stack should be the one that was pushed");
        // also verify that the object stack is untouched
        assertTrue(mic.isObjectStackEmpty(), "Object stack must remain untouched by pushModel");
    }

    @Test
    void pushModel_multipleModels_maintainsLIFOOrder() {
        // GIVEN
        Model first = mock(Model.class);
        Model second = mock(Model.class);
        // WHEN
        mic.pushModel(first);
        mic.pushModel(second);
        // THEN
        assertFalse(mic.isModelStackEmpty());
        // The most recent push should be on top
        assertSame(second, mic.peekModel(), "Second model should be on top after two pushes");
        // Pop should return models in reverse order of insertion
        Model poppedSecond = mic.popModel();
        assertSame(second, poppedSecond, "First pop should return the second model");
        Model poppedFirst = mic.popModel();
        assertSame(first, poppedFirst, "Second pop should return the first model");
        // After popping all, the stack must be empty again
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after popping all models");
    }

    /* --------------------------------------------------------------
     * 1. Basic functionality – already covered by the original tests,
     *    but we use concrete SimpleModel instances for completeness.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_singleModel_basicFunctionality() {
        Model model = new SimpleModel("first");
        mic.pushModel(model);
        assertFalse(mic.isModelStackEmpty(), "Stack must not be empty after push");
        assertSame(model, mic.peekModel(), "peekModel should return the pushed instance");
        assertEquals(1, getModelStackSize(), "Stack size should be 1");
    }

    @Test
    void pushModel_twoModels_maintainsLIFO() {
        Model first = new SimpleModel("first");
        Model second = new SimpleModel("second");
        mic.pushModel(first);
        mic.pushModel(second);
        assertEquals(2, getModelStackSize(), "Stack size should be 2 after two pushes");
        assertSame(second, mic.peekModel(), "Second model should be on top");
        assertSame(second, mic.popModel(), "First pop returns second");
        assertSame(first, mic.popModel(), "Second pop returns first");
        assertTrue(mic.isModelStackEmpty(), "Stack must be empty after popping all");
    }

    /* --------------------------------------------------------------
     * 2. Null argument – Stack.push permits null, so no exception expected.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_nullArgument_isAccepted() {
        // push a null reference
        mic.pushModel(null);
        assertEquals(1, getModelStackSize(), "Stack size should increase even for null");
        assertTrue(!mic.isModelStackEmpty(), "Stack must not be empty");
        assertNull(mic.peekModel(), "peekModel should return null");
        assertNull(mic.popModel(), "popModel should return null");
        assertTrue(mic.isModelStackEmpty(), "Stack should be empty after popping the null entry");
    }

    /* --------------------------------------------------------------
     * 3. Repeated pushes of the same instance.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_sameInstanceMultipleTimes() {
        Model shared = new SimpleModel("shared");
        mic.pushModel(shared);
        mic.pushModel(shared);
        mic.pushModel(shared);
        assertEquals(3, getModelStackSize(), "Stack size must be 3 after three pushes");
        assertSame(shared, mic.peekModel(), "Top of stack must be the shared instance");
        assertSame(shared, mic.popModel(), "First pop returns shared");
        assertSame(shared, mic.popModel(), "Second pop returns shared");
        assertSame(shared, mic.popModel(), "Third pop returns shared");
        assertTrue(mic.isModelStackEmpty(), "Stack must be empty now");
    }

    /* --------------------------------------------------------------
     * 4. Push after an intermediate pop.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_afterIntermediatePop_preservesOrder() {
        Model a = new SimpleModel("A");
        Model b = new SimpleModel("B");
        Model c = new SimpleModel("C");
        mic.pushModel(a);
        mic.pushModel(b);
        assertSame(b, mic.popModel(), "Popped B");
        mic.pushModel(c);
        assertEquals(2, getModelStackSize(), "Stack size should be 2 (A and C)");
        assertSame(c, mic.peekModel(), "C should be on top");
        assertSame(c, mic.popModel(), "Pop returns C");
        assertSame(a, mic.popModel(), "Pop returns A");
        assertTrue(mic.isModelStackEmpty(), "Stack empty after all pops");
    }

    /* --------------------------------------------------------------
     * 5. Large number of pushes (stress test).
     * -------------------------------------------------------------- */
    @Test
    void pushModel_hundredModels_stressTest() {
        final int COUNT = 100;
        // push 100 distinct models
        IntStream.rangeClosed(1, COUNT).forEach(i -> mic.pushModel(new SimpleModel("model" + i)));
        assertEquals(COUNT, getModelStackSize(), "Stack size should be 100");
        Model top = mic.peekModel();
        assertTrue(top instanceof SimpleModel && ((SimpleModel) top).name.equals("model100"), "Top of stack must be the 100th model");
        // pop all and verify order
        for (int i = COUNT; i >= 1; i--) {
            Model m = mic.popModel();
            assertTrue(m instanceof SimpleModel && ((SimpleModel) m).name.equals("model" + i), "Popped model should follow LIFO order");
        }
        assertTrue(mic.isModelStackEmpty(), "Stack must be empty after popping all 100 models");
    }

    /* --------------------------------------------------------------
     * 6. topModel field must stay untouched by pushModel.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_doesNotAffectTopModel() {
        Model oldTop = new SimpleModel("oldTop");
        // set the separate topModel field
        mic.setTopModel(oldTop);
        Model newModel = new SimpleModel("newTop");
        mic.pushModel(newModel);
        assertSame(oldTop, mic.getTopModel(), "getTopModel should still return the original top model");
        assertSame(newModel, mic.peekModel(), "peekModel reflects the newly pushed model");
        assertEquals(1, getModelStackSize(), "Stack size increased by one");
    }

    /* --------------------------------------------------------------
     * 7. Push after a null entry – ensure ordering with mixed null/non‑null.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_afterNullEntry_mixedOrdering() {
        Model after = new SimpleModel("afterNull");
        // first a null entry
        mic.pushModel(null);
        // then a real model
        mic.pushModel(after);
        assertEquals(2, getModelStackSize(), "Stack size should be 2");
        assertSame(after, mic.peekModel(), "Top should be the non‑null model");
        assertSame(after, mic.popModel(), "First pop returns the non‑null model");
        assertNull(mic.popModel(), "Second pop returns the previously pushed null");
        assertTrue(mic.isModelStackEmpty(), "Stack empty after both pops");
    }

    /* --------------------------------------------------------------
     * 8. Subclass of Model – ComplexModel.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_subclassOfModel_isHandledCorrectly() {
        Model complex = new ComplexModel("complex", 42);
        mic.pushModel(complex);
        assertFalse(mic.isModelStackEmpty(), "Stack must not be empty");
        assertSame(complex, mic.peekModel(), "peekModel must return the exact ComplexModel instance");
    }

    /* --------------------------------------------------------------
     * 9. modelStack is null – expect NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void pushModel_whenModelStackIsNull_throwsNPE() {
        // Create a fresh instance and then nullify its internal stack
        nullifyModelStack();
        Model any = new SimpleModel("any");
        assertThrows(NullPointerException.class, () -> mic.pushModel(any), "Calling pushModel with a null internal stack should throw NPE");
    }
}
