package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AllowModelFilter_decide_Test {

    private AllowModelFilter filter;

    /**
     * Simple concrete Model implementation used for testing.
     */
    static class TestModel extends Model {
        // No additional behavior needed for the current tests.
    }

    static class OtherModel extends Model {
        // Represents a different Model type.
    }

    /**
     * Simple concrete {@link Model} implementation used for testing.
     */
    static class SimpleModelA extends Model {
        // No additional behavior required.
    }

    /**
     * Another concrete {@link Model} implementation, distinct from {@link SimpleModelA}.
     */
    static class SimpleModelB extends Model {
        // No additional behavior required.
    }

    /**
     * Subclass of {@link SimpleModelA}. Used to verify that {@code ==}
     * comparison (not {@code instanceof}) is performed.
     */
    static class SimpleModelASub extends SimpleModelA {
        // No additional behavior required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default, allow only SimpleModelA instances.
        filter = new AllowModelFilter(SimpleModelA.class);
    }

    /**
     * Provides arguments for the neutral‑reply tests.
     *
     * @return a stream of {@link Arguments} where each argument consists of:
     *         <ul>
     *           <li>the {@link AllowModelFilter} instance to use,
     *           <li>the {@link Model} instance to pass to {@code decide},
     *           <li>a description for the assertion message.
     *         </ul>
     */
    private static Stream<Arguments> neutralReplyProvider() {
        // Case 1: allowed type = SimpleModelA, model = SimpleModelB (different concrete class)
        AllowModelFilter filterDiff = new AllowModelFilter(SimpleModelA.class);
        Model modelB = new SimpleModelB();
        // Case 2: allowed type = SimpleModelA, model = SimpleModelASub (subclass)
        Model modelSub = new SimpleModelASub();
        // Case 3: allowed type = Model interface, model = SimpleModelA (concrete class)
        AllowModelFilter filterInterface = new AllowModelFilter(Model.class);
        Model modelA = new SimpleModelA();
        return Stream.of(Arguments.of(filterDiff, modelB, "NEUTRAL expected when model class differs from allowed type."), Arguments.of(filterDiff, modelSub, "NEUTRAL expected when model is a subclass of the allowed type (equality uses ==)."), Arguments.of(filterInterface, modelA, "NEUTRAL expected when allowed type is an interface (Model.class)."));
    }

    @Test
    void decide_ShouldReturnAccept_WhenModelIsOfAllowedType() {
        // given
        // Use the same type that the filter is configured to allow (SimpleModelA)
        Model allowedModel = new SimpleModelA();
        // when
        FilterReply reply = filter.decide(allowedModel);
        // then
        assertEquals(FilterReply.ACCEPT, reply, "Filter should ACCEPT when the model type matches the allowed type.");
    }

    @Test
    void decide_ShouldReturnNeutral_WhenModelIsNotOfAllowedType() {
        // given
        Model otherModel = new OtherModel();
        // when
        FilterReply reply = filter.decide(otherModel);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, "Filter should return NEUTRAL when the model type does not match the allowed type.");
    }

    @Test
    void decide_ShouldReturnAccept_WhenModelClassExactlyMatchesAllowedType() {
        // given
        Model model = new SimpleModelA();
        // when
        FilterReply reply = filter.decide(model);
        // then
        assertEquals(FilterReply.ACCEPT, reply, "Filter must ACCEPT when the model's concrete class equals the allowed type.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("neutralReplyProvider")
    void decide_ShouldReturnNeutral_ForMismatchedOrSubclassModels(AllowModelFilter filterUnderTest, Model model, String description) {
        // when
        FilterReply reply = filterUnderTest.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, reply, description);
    }

    @Test
    void decide_ShouldThrowNullPointerException_WhenModelIsNull() {
        // given
        Model nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> filter.decide(nullModel), "Calling decide(null) should propagate NullPointerException from model.getClass().");
    }
}
