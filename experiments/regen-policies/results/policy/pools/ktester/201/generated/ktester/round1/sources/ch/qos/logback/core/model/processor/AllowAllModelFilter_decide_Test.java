package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AllowAllModelFilter_decide_Test {

    private AllowAllModelFilter filter;

    @Mock
    private Model // Mockito will create a mock for Model
    mockModel;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has a default constructor, no dependencies.
        filter = new AllowAllModelFilter();
    }

    /**
     * Supplies non‑null {@link Model} instances for the parameterized test above.
     */
    private static Stream<Model> modelProvider() {
        // A Mockito mock
        Model mock = mock(Model.class);
        // An anonymous concrete implementation (if Model is a class, this still works)
        Model anonymous = new Model() {
        };
        return Stream.of(mock, anonymous);
    }

    @Test
    void decide_ShouldReturnAccept_ForAnyModel() {
        // GIVEN: a mock Model instance (the filter does not inspect it)
        // WHEN: decide is invoked
        FilterReply result = filter.decide(mockModel);
        // THEN: the filter always accepts
        assertEquals(FilterReply.ACCEPT, result, "AllowAllModelFilter.decide should always return FilterReply.ACCEPT");
    }

    @Test
    void decide_ShouldReturnAccept_WhenModelIsNull() {
        // GIVEN: a null Model reference
        // WHEN: decide is invoked
        FilterReply result = filter.decide(null);
        // THEN: the filter still returns ACCEPT (no NPE is thrown)
        assertEquals(FilterReply.ACCEPT, result, "AllowAllModelFilter.decide should return ACCEPT even when the model is null");
    }

    /**
     * Parameterized version that runs the same assertion for a variety of inputs:
     * <ul>
     *   <li>{@code null}</li>
     *   <li>a Mockito mock</li>
     *   <li>a freshly instantiated anonymous Model implementation</li>
     * </ul>
     * This demonstrates that the contract holds for any possible {@link Model}
     * instance without having to duplicate test code.
     */
    @ParameterizedTest
    @NullSource
    @MethodSource("modelProvider")
    void decide_ShouldAlwaysReturnAccept_ForVariousModels(Model model) {
        // WHEN
        FilterReply result = filter.decide(model);
        // THEN
        assertEquals(FilterReply.ACCEPT, result, () -> "AllowAllModelFilter.decide must return ACCEPT for model: " + model);
    }
}
