package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DenyModelFilter_decide_Test {

    private DenyModelFilter filter;

    private Class<? extends Model> deniedModelType;

    /**
     * Dummy model class that will NOT be denied
     */
    static class DummyOtherModel extends Model {
        // No implementation needed for this test
    }

    /**
     * Model that will be denied by the filter.
     */
    static class DummyDeniedModel extends Model {
        // No behaviour needed for the test
    }

    /**
     * Simple model referenced by the JSON‑driven test case.
     */
    static class SimpleModel extends Model {
        // No behaviour needed for the test
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the filter with the class that should be denied
        deniedModelType = DummyDeniedModel.class;
        filter = new DenyModelFilter(deniedModelType);
    }

    /**
     * Supplies a stream of model instances whose class does NOT equal {@code deniedModelType}.
     */
    static Stream<Model> nonDeniedModelProvider() {
        // Explicitly specify the generic type so the compiler knows the common super‑type.
        return Stream.<Model>of(new DummyOtherModel(), new SimpleModel());
    }

    @Test
    void decide_ShouldReturnDeny_WhenModelClassMatchesDeniedType() {
        // given
        Model model = new DummyDeniedModel();
        // when
        FilterReply result = filter.decide(model);
        // then
        assertEquals(FilterReply.DENY, result, "Filter should deny a model whose class matches the denied type");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenModelClassDoesNotMatchDeniedType() {
        // given
        Model model = new DummyOtherModel();
        // when
        FilterReply result = filter.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, result, "Filter should return neutral for a model whose class does not match the denied type");
    }

    /**
     * JSON‑driven test: a {@link SimpleModel} instance should be denied when the
     * filter is constructed with {@code SimpleModel.class} as the denied type.
     */
    @Test
    void decide_ShouldReturnDeny_WhenModelIsSimpleModelAndDenied() {
        // re‑initialise the filter for this specific scenario
        DenyModelFilter simpleModelFilter = new DenyModelFilter(SimpleModel.class);
        Model model = new SimpleModel();
        FilterReply result = simpleModelFilter.decide(model);
        assertEquals(FilterReply.DENY, result, "When the denied type is SimpleModel, an instance of SimpleModel must be denied");
    }

    /**
     * Verifies that passing {@code null} to {@code decide} results in a
     * {@link NullPointerException}. The implementation calls {@code model.getClass()}
     * without a null‑check, so NPE is the expected behaviour.
     */
    @Test
    void decide_ShouldThrowNullPointerException_WhenModelIsNull() {
        // given
        Model nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> filter.decide(nullModel), "Calling decide(null) should throw NullPointerException");
    }

    /**
     * Parameterised test that asserts any model not matching the denied type
     * yields {@code NEUTRAL}. Demonstrates usage of {@code @MethodSource}.
     */
    @ParameterizedTest(name = "[{index}] model={0}")
    @MethodSource("nonDeniedModelProvider")
    void decide_ShouldReturnNeutral_ForVariousNonDeniedModels(Model model) {
        // when
        FilterReply result = filter.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, result, "Model of type " + model.getClass().getSimpleName() + " should be neutral");
    }
}
