package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
// <-- added
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_pushModel_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    SaxEventInterpretationContext interpretationContext;

    /**
     * Testable subclass that adds a helper to check stack emptiness via reflection.
     */
    private static class TestableSaxEventInterpretationContext extends SaxEventInterpretationContext {

        TestableSaxEventInterpretationContext(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        /**
         * Returns true if the internal model stack is empty.
         */
        public boolean isModelStackEmpty() {
            try {
                java.lang.reflect.Field f = SaxEventInterpretationContext.class.getDeclaredField("modelStack");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Stack<Model> stack = (Stack<Model>) f.get(this);
                return stack.isEmpty();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Simple {@link Model} implementation that carries an identifier.
     */
    private static class DummyModel extends Model {

        protected final String id;

        DummyModel(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "DummyModel{id='" + id + "'}";
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof DummyModel) && Objects.equals(id, ((DummyModel) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Model containing special characters in its fields.
     */
    private static class SpecialModel extends Model {

        private final String id;

        private final String description;

        SpecialModel(String id, String description) {
            this.id = id;
            this.description = description;
        }

        @Override
        public String toString() {
            return "SpecialModel{id='" + id + "', description='" + description + "'}";
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof SpecialModel))
                return false;
            SpecialModel other = (SpecialModel) o;
            return Objects.equals(id, other.id) && Objects.equals(description, other.description);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, description);
        }
    }

    /**
     * Subclass of {@link DummyModel} to verify polymorphic handling.
     */
    private static class SubclassModel extends DummyModel {

        SubclassModel(String id) {
            super(id);
        }

        @Override
        public String toString() {
            return "SubclassModel{id='" + super.id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor requires a Context and a SaxEventInterpreter.
        // Both are provided as Mockito mocks.
        interpretationContext = new TestableSaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stack is cleared after each test to avoid cross‑test contamination.
        while (!interpretationContext.isModelStackEmpty()) {
            interpretationContext.popModel();
        }
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(new DummyModel("A")), Arguments.of(new DummyModel("B")));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// null model case
        Arguments.of("null model", null, null), // push X, pop, then push Y (represented by two pushes with a pop in between)
        Arguments.of("push X then Y after pop", new DummyModel("X"), new DummyModel("Y")), // same instance pushed twice
        Arguments.of("duplicate same instance", new DummyModel("Y"), new DummyModel("Y")));
    }

    private static Stream<Arguments> robustnessProvider() {
        // Ten distinct DummyModel instances
        List<Model> tenModels = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tenModels.add(new DummyModel(String.valueOf(i)));
        }
        return Stream.of(Arguments.of("ten distinct models", tenModels), Arguments.of("special model", Collections.singletonList(new SpecialModel("S", "Contains special chars !@#$%^&*()"))), Arguments.of("subclass model", Collections.singletonList(new SubclassModel("C"))));
    }

    @Test
    void pushModel_shouldAddModelToStack_andMakeItPeekable() {
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        assertFalse(interpretationContext.isModelStackEmpty(), "Model stack should not be empty after pushModel");
        assertSame(model, interpretationContext.peekModel(), "peekModel should return the model that was just pushed");
    }

    @Test
    void pushModel_multipleCalls_shouldMaintainLIFOOrder() {
        Model firstModel = mock(Model.class);
        Model secondModel = mock(Model.class);
        interpretationContext.pushModel(firstModel);
        interpretationContext.pushModel(secondModel);
        assertFalse(interpretationContext.isModelStackEmpty(), "Model stack should contain elements after two pushes");
        assertSame(secondModel, interpretationContext.peekModel(), "peekModel should return the most recently pushed model");
        Model popped = interpretationContext.popModel();
        assertSame(secondModel, popped, "First pop should return the second model");
        assertSame(firstModel, interpretationContext.peekModel(), "After popping the second model, peek should return the first model");
    }

    @Test
    void pushModel_thenPopModel_shouldResultInEmptyStack() {
        Model model = mock(Model.class);
        interpretationContext.pushModel(model);
        Model popped = interpretationContext.popModel();
        assertSame(model, popped, "popModel should return the model that was pushed");
        assertTrue(interpretationContext.isModelStackEmpty(), "Model stack should be empty after popping the only element");
    }

    @Test
    void pushModel_nullModel_isAcceptedAndBehavesCorrectly() {
        Model nullModel = null;
        interpretationContext.pushModel(nullModel);
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should not be empty after pushing null");
        assertNull(interpretationContext.peekModel(), "peekModel should return null after pushing null");
        assertNull(interpretationContext.popModel(), "popModel should return null for a null entry");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping the null entry");
    }

    @Test
    void pushModel_duplicateInstance_twice_preservesDistinctEntries() {
        DummyModel model = new DummyModel("Y");
        interpretationContext.pushModel(model);
        interpretationContext.pushModel(model);
        assertSame(model, interpretationContext.peekModel(), "peekModel should return the instance pushed last");
        Model firstPop = interpretationContext.popModel();
        assertSame(model, firstPop, "First pop should return the last pushed instance");
        Model secondPop = interpretationContext.popModel();
        assertSame(model, secondPop, "Second pop should return the first pushed instance");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after both pops");
    }

    @Test
    void pushPopPush_sequence_resetsStackCorrectly() {
        DummyModel first = new DummyModel("X");
        DummyModel second = new DummyModel("Y");
        interpretationContext.pushModel(first);
        Model poppedFirst = interpretationContext.popModel();
        assertSame(first, poppedFirst, "First pop should return the first model");
        interpretationContext.pushModel(second);
        assertSame(second, interpretationContext.peekModel(), "peekModel should now return the second model");
        Model poppedSecond = interpretationContext.popModel();
        assertSame(second, poppedSecond, "Second pop should return the second model");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after the final pop");
    }

    @Test
    void pushModel_tenDistinctModels_maintainsLIFOOrder() {
        List<DummyModel> models = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            models.add(new DummyModel(String.valueOf(i)));
        }
        models.forEach(interpretationContext::pushModel);
        assertEquals(new DummyModel("9"), interpretationContext.peekModel(), "peekModel should return the last pushed model (id='9')");
        List<DummyModel> popped = new ArrayList<>();
        while (!interpretationContext.isModelStackEmpty()) {
            popped.add((DummyModel) interpretationContext.popModel());
        }
        Collections.reverse(popped);
        assertEquals(models, popped, "Popping ten times should return models in reverse order (9 down to 0)");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after all pops");
    }

    @Test
    void pushModel_specialModel_isStoredWithoutAlteration() {
        SpecialModel special = new SpecialModel("S", "Contains special chars !@#$%^&*()");
        interpretationContext.pushModel(special);
        assertSame(special, interpretationContext.peekModel(), "peekModel should return the exact SpecialModel instance");
        assertSame(special, interpretationContext.popModel(), "popModel should return the same SpecialModel instance");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping the special model");
    }

    @Test
    void pushModel_subclassModel_isHandledPolymorphically() {
        SubclassModel subclass = new SubclassModel("C");
        interpretationContext.pushModel(subclass);
        assertSame(subclass, interpretationContext.peekModel(), "peekModel should return the SubclassModel instance");
        assertSame(subclass, interpretationContext.popModel(), "popModel should return the SubclassModel instance");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping the subclass model");
    }

    // Group: pushModel basic functionality (single push)
    @ParameterizedTest(name = "{index} => model={0}")
    @MethodSource("basicFunctionalityProvider")
    void pushModel_basicFunctionality(DummyModel model) {
        interpretationContext.pushModel(model);
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should not be empty after push");
        assertSame(model, interpretationContext.peekModel(), "peekModel should return the pushed model");
        Model popped = interpretationContext.popModel();
        assertSame(model, popped, "popModel should return the same model");
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after pop");
    }

    // Group: pushModel edge cases (null, reset after pop, duplicate instance)
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("edgeCasesProvider")
    void pushModel_edgeCases(String description, Model first, Model second) {
        interpretationContext.pushModel(first);
        assertFalse(interpretationContext.isModelStackEmpty(), "Stack should contain the first pushed element");
        assertSame(first, interpretationContext.peekModel(), "peekModel should return the first pushed element");
        if (second != null) {
            interpretationContext.pushModel(second);
            assertSame(second, interpretationContext.peekModel(), "After second push, peekModel should return the second element");
        }
        List<Model> popped = new ArrayList<>();
        while (!interpretationContext.isModelStackEmpty()) {
            popped.add(interpretationContext.popModel());
        }
        List<Model> expected = new ArrayList<>();
        if (second != null)
            expected.add(second);
        expected.add(first);
        assertEquals(expected, popped, "Popped elements should follow LIFO order for case: " + description);
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after popping all elements");
    }

    // Group: pushModel robustness (multiple pushes, special chars, subclass)
    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("robustnessProvider")
    void pushModel_robustness(String description, List<Model> models) {
        models.forEach(interpretationContext::pushModel);
        Model last = models.get(models.size() - 1);
        assertSame(last, interpretationContext.peekModel(), "peekModel should return the last pushed model for case: " + description);
        List<Model> popped = new ArrayList<>();
        while (!interpretationContext.isModelStackEmpty()) {
            popped.add(interpretationContext.popModel());
        }
        List<Model> expected = new ArrayList<>(models);
        Collections.reverse(expected);
        assertEquals(expected, popped, "Popped order should be LIFO for case: " + description);
        assertTrue(interpretationContext.isModelStackEmpty(), "Stack should be empty after all pops for case: " + description);
    }
}
