package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AllowAllModelFilter_decide_Test {

    private AllowAllModelFilter filter;

    @Mock
    private Model // a dummy model; its behaviour is irrelevant for this filter
    mockModel;

    /**
     * A minimal stub that extends {@link Model} without any behaviour.
     */
    private static class DummyModel extends Model {
        // No additional fields or methods – serves only as a concrete instance.
    }

    /**
     * A more complex stub that carries some internal state.
     */
    private static class ComplexModel extends Model {

        private final String id;

        private final int number;

        ComplexModel(String id, int number) {
            this.id = id;
            this.number = number;
        }

        // Getters are not required for the test but illustrate a richer model.
        public String getId() {
            return id;
        }

        public int getNumber() {
            return number;
        }
    }

    /**
     * A mutable model whose observable state can be inspected before and after
     * the filter invocation.
     */
    private static class MutableModel extends Model {

        private String state;

        MutableModel(String state) {
            this.state = state;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of the filter under test.
        filter = new AllowAllModelFilter();
        // The @Mock annotation already provides a mock Model instance.
    }

    /**
     * Supplies a stream of model instances (including {@code null}) to the
     * parameterized test above.
     */
    private static Stream<Arguments> provideModelsForAccept() {
        return Stream.of(// null model – implementation does not dereference the argument.
        Arguments.of((Model) null), // a minimal stub implementation of Model (no fields).
        Arguments.of(new DummyModel()), // a more elaborate Model implementation with internal state.
        Arguments.of(new ComplexModel("test-id", 42)));
    }

    @Test
    void decide_ShouldReturnAccept_ForAnyModel() {
        // WHEN: the filter decides on the (mocked) model.
        FilterReply result = filter.decide(mockModel);
        // THEN: the result must be ACCEPT.
        assertEquals(FilterReply.ACCEPT, result, "AllowAllModelFilter.decide should always return FilterReply.ACCEPT");
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering the "null", dummy, and complex cases.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => model={0}")
    @MethodSource("provideModelsForAccept")
    void decide_ShouldReturnAccept_ForVariousModels(Model model) {
        // WHEN: the filter decides on the supplied model (which may be null).
        FilterReply result = filter.decide(model);
        // THEN: the result must always be ACCEPT.
        assertEquals(FilterReply.ACCEPT, result, "AllowAllModelFilter.decide should always return FilterReply.ACCEPT");
    }

    /* --------------------------------------------------------------
     *  Idempotence test – calling decide twice on the same instance.
     * -------------------------------------------------------------- */
    @Test
    void decide_ShouldReturnAccept_WhenCalledMultipleTimesOnSameModel() {
        // GIVEN: a shared model instance.
        Model sharedModel = new DummyModel();
        // WHEN: decide is invoked twice.
        FilterReply first = filter.decide(sharedModel);
        FilterReply second = filter.decide(sharedModel);
        // THEN: both invocations must return ACCEPT.
        assertEquals(FilterReply.ACCEPT, first, "First call should return ACCEPT");
        assertEquals(FilterReply.ACCEPT, second, "Second call should also return ACCEPT, demonstrating idempotence");
    }

    /* --------------------------------------------------------------
     *  Mutation safety test – the filter must not alter the supplied model.
     * -------------------------------------------------------------- */
    @Test
    void decide_ShouldNotMutateModel_StateRemainsUnchanged() {
        // GIVEN: a mutable model with observable state.
        MutableModel mutable = new MutableModel("initial");
        // Capture the state before invoking the filter.
        String stateBefore = mutable.getState();
        // WHEN: the filter decides on the mutable model.
        FilterReply result = filter.decide(mutable);
        // THEN: the result is ACCEPT and the model's state is unchanged.
        assertEquals(FilterReply.ACCEPT, result, "Filter should return ACCEPT even for mutable models");
        assertEquals(stateBefore, mutable.getState(), "AllowAllModelFilter.decide must not modify the supplied Model");
    }
}
