package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_getContext_Test {

    // Mock of the dependent class
    @Mock
    MockInitialContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field)
        MockitoAnnotations.openMocks(this);
        // Inject the mock into the static field of the class under test.
        // The field has package‑private visibility, so it is directly accessible.
        MockInitialContextFactory.mic = mockContext;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean the static field to avoid side‑effects between tests
        MockInitialContextFactory.mic = null;
    }

    /**
     * Supplies the three test scenarios together with the expected null‑ness of the result.
     *
     * @return a stream of arguments for the parameterized test
     */
//     private static Stream<Arguments> scenarioProvider() {
//         return Stream.of(Arguments.of(Scenario.NOT_INITIALIZED, true), Arguments.of(Scenario.AFTER_INITIALIZE, false), Arguments.of(Scenario.AFTER_CLEAR, true));
//     }

    @Test
    void getContext_returnsTheInitializedMock() {
        // given – the static field has been set in @BeforeEach (mockContext)
        // when
        MockInitialContext result = MockInitialContextFactory.getContext();
        // then
        assertNotNull(result, "getContext() should not return null when the factory has been initialized");
        assertSame(mockContext, result, "getContext() should return the instance that was stored in the static field");
    }

    @Test
    void getContext_returnsNullWhenNotInitialized() {
        // given – explicitly clear the static field
        MockInitialContextFactory.mic = null;
        // when
        MockInitialContext result = MockInitialContextFactory.getContext();
        // then
        assertNull(result, "getContext() should return null when the factory has not been initialized");
    }

    /**
     * Parameterized test that drives the three scenarios from the JSON specification.
     *
     * @param scenario   the situation to prepare before invoking {@code getContext()}
     * @param expectNull whether the returned value is expected to be {@code null}
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("scenarioProvider")
//     void getContext_behaviourAccordingToFactoryState(Scenario scenario, boolean expectNull) {
//         // --------------------------------------------------------------------
//         // Arrange – prepare the static field according to the scenario
//         // --------------------------------------------------------------------
//         switch(scenario) {
//             case NOT_INITIALIZED:
//                 MockInitialContextFactory.mic = null;
//                 break;
//             case AFTER_INITIALIZE:
//                 // Let the real initialise method create a concrete instance.
//                 MockInitialContextFactory.initialize();
//                 break;
//             case AFTER_CLEAR:
//                 // First initialise, then clear the static field.
//                 MockInitialContextFactory.initialize();
//                 MockInitialContextFactory.mic = null;
//                 break;
//             default:
//                 throw new IllegalArgumentException("Unsupported scenario: " + scenario);
//         }
//         // --------------------------------------------------------------------
//         // Act – invoke the method under test
//         // --------------------------------------------------------------------
//         MockInitialContext result = MockInitialContextFactory.getContext();
//         // --------------------------------------------------------------------
//         // Assert – verify the contract for each scenario
//         // --------------------------------------------------------------------
//         if (expectNull) {
//             assertNull(result, () -> String.format("Scenario %s: expected null but got %s", scenario, result));
//         } else {
//             assertNotNull(result, () -> String.format("Scenario %s: expected a non‑null instance", scenario));
//         }
//     }
}