package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DenyAllModelFilter_decide_Test {

    private DenyAllModelFilter filter;

    /**
     * Minimal concrete implementation of {@link Model} used for testing.
     * The actual {@code Model} class has no methods relevant to this filter,
     * so an empty subclass suffices.
     */
    private static class DummyModel extends Model {
        // No additional behavior required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        filter = new DenyAllModelFilter();
    }

    /**
     * Supplies the different {@link Model} instances used by the parameterized test.
     */
    private static Stream<Arguments> modelProvider() {
        // 1. null model
        Arguments nullArg = Arguments.of((Model) null);
        // 2. a simple concrete implementation of Model
        Model dummy = new DummyModel();
        Arguments dummyArg = Arguments.of(dummy);
        // 3. a Mockito mock
        Model mock = mock(Model.class);
        Arguments mockArg = Arguments.of(mock);
        return Stream.of(nullArg, dummyArg, mockArg);
    }

    @Test
    void decide_ShouldAlwaysReturnDeny_WhenModelIsProvided() {
        // given
        Model model = mock(Model.class);
        // when
        FilterReply result = filter.decide(model);
        // then
        assertEquals(FilterReply.DENY, result, "DenyAllModelFilter.decide should always return FilterReply.DENY");
    }

    @Test
    void decide_ShouldAlwaysReturnDeny_WhenModelIsNull() {
        // given
        Model nullModel = null;
        // when
        FilterReply result = filter.decide(nullModel);
        // then
        assertEquals(FilterReply.DENY, result, "DenyAllModelFilter.decide should return FilterReply.DENY even for a null model");
    }

    /**
     * Existing explicit test – verifies that a Mockito mock does not affect the outcome.
     */
    @Test
    void decide_ShouldAlwaysReturnDeny_WhenModelIsMock() {
        // given
        Model model = mock(Model.class);
        // when
        FilterReply result = filter.decide(model);
        // then
        assertEquals(FilterReply.DENY, result, "DenyAllModelFilter.decide should always return FilterReply.DENY");
    }

    /**
     * Parameterized test that runs the same assertion for three different kinds of input:
     * <ol>
     *   <li>{@code null}</li>
     *   <li>A concrete {@link DummyModel} instance</li>
     *   <li>A Mockito mock of {@link Model}</li>
     * </ol>
     */
    @ParameterizedTest(name = "{index} => model={0}")
    @MethodSource("modelProvider")
    void decide_ShouldAlwaysReturnDeny_ForVariousModels(Model model) {
        // when
        FilterReply result = filter.decide(model);
        // then
        assertEquals(FilterReply.DENY, result, "DenyAllModelFilter.decide must always return FilterReply.DENY regardless of the supplied model");
    }
}
