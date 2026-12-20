package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DenyAllModelFilter_decide_Test {

    private DenyAllModelFilter filter;

    @Mock
    private Model mockModel;

    /**
     * Simple concrete implementation of {@link Model} used solely for testing.
     * The class does not add any behaviour – it merely satisfies the type system.
     */
    private static class SimpleModel extends Model {
        // No additional behaviour required for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test.
        filter = new DenyAllModelFilter();
        // Mockito will initialise mockModel automatically because of @Mock.
    }

    /**
     * Supplies a stream of arguments covering the different ways a {@link Model}
     * can be presented to the filter.
     */
    private static Stream<Arguments> modelProvider() {
        // 1. Mockito mock (already covered by a dedicated test, but included here for completeness)
        Model mock = mock(Model.class);
        // 2. Anonymous implementation – assumes Model is a class that can be subclassed.
        Model anonymous = new Model() {
        };
        // 3. Concrete dummy implementation.
        Model dummy = new SimpleModel();
        // 4. Null model (also covered by a dedicated test, but added to the parameterised set).
        Model nullModel = null;
        return Stream.of(Arguments.of(mock, "Mockito mock of Model"), Arguments.of(anonymous, "Anonymous implementation of Model"), Arguments.of(dummy, "Concrete dummy implementation of Model (SimpleModel)"), Arguments.of(nullModel, "null Model reference"));
    }

    @Test
    void decide_ShouldAlwaysReturnDeny_ForAnyModel() {
        // GIVEN: a mock Model (its behaviour is irrelevant for this filter)
        // mockModel is already created by Mockito.
        // WHEN: the decide method is invoked
        FilterReply result = filter.decide(mockModel);
        // THEN: the result must be FilterReply.DENY
        assertEquals(FilterReply.DENY, result);
    }

    @Test
    void decide_ShouldReturnDeny_WhenModelIsNull() {
        // GIVEN: a null model reference
        // WHEN: the decide method is invoked with null
        FilterReply result = filter.decide(null);
        // THEN: the filter still returns DENY
        assertEquals(FilterReply.DENY, result);
    }

    /**
     * Basic sanity check – the filter must always deny when a Mockito mock is supplied.
     */
    @Test
    void decide_ShouldAlwaysReturnDeny_ForMockitoMock() {
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.DENY, result);
    }

    /**
     * Parameterized test that exercises the filter with a variety of model instances.
     *
     * @param model       the {@link Model} instance supplied to {@code decide}
     * @param description textual description used for debugging / reporting
     */
    @ParameterizedTest(name = "{index} => {1}")
    @MethodSource("modelProvider")
    @DisplayName("decide_ShouldAlwaysReturnDeny_ForVariousModelImplementations")
    void decide_ShouldAlwaysReturnDeny_ForVariousModels(Model model, String description) {
        // WHEN
        FilterReply result = filter.decide(model);
        // THEN
        assertEquals(FilterReply.DENY, result, "Failed for scenario: " + description);
    }

    /**
     * Demonstrates that repeated invocations with the same argument (including {@code null})
     * consistently return {@link FilterReply#DENY}, confirming the filter's stateless nature.
     */
    @Test
    void decide_ShouldReturnDeny_OnRepeatedInvocations() {
        // GIVEN
        Model[] models = { null, mockModel };
        for (Model m : models) {
            // First call
            FilterReply first = filter.decide(m);
            // Second call
            FilterReply second = filter.decide(m);
            // THEN
            assertEquals(FilterReply.DENY, first, "First invocation should return DENY");
            assertEquals(FilterReply.DENY, second, "Second invocation should also return DENY");
        }
    }
}
