package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextPropertyAction_end_Test {

    /**
     * Instance of the class under test.
     */
    private ContextPropertyAction action;

    /**
     * Mocked dependencies required to build a {@link SaxEventInterpretationContext}.
     */
    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    /**
     * The interpretation context passed to the {@code end} method.
     */
    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks annotated with @Mock.
        MockitoAnnotations.openMocks(this);
        // Build a real SaxEventInterpretationContext using the mocked collaborators.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Create a fresh instance of the Action under test.
        action = new ContextPropertyAction();
    }

    /**
     * Supplies the argument combinations for {@link #end_ShouldNeverThrowNorInteract}.
     *
     * <p>We create fresh mocks for {@link SaxEventInterpretationContext} where a
     * non‑null context is required; this avoids accidental coupling with the
     * {@code interpretationContext} field initialised in {@code @BeforeEach}.</p>
     */
    Stream<Arguments> provideEndParameters() {
        // 1. Standard case – both parameters non‑null.
        SaxEventInterpretationContext nonNullEc1 = Mockito.mock(SaxEventInterpretationContext.class);
        // 2. Null context, non‑null name.
        // 3. Non‑null context, null name.
        SaxEventInterpretationContext nonNullEc2 = Mockito.mock(SaxEventInterpretationContext.class);
        // 4. Both parameters null.
        return Stream.of(// Standard case: a non‑null interpretation context and a valid property name.
        Arguments.of(nonNullEc1, "propertyName"), // Edge case: null interpretation context, valid property name.
        Arguments.of(null, "propertyName"), // Edge case: non‑null interpretation context, null property name.
        Arguments.of(nonNullEc2, null), // Edge case: both parameters null.
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("end() should complete without throwing ActionException")
    void end_ShouldNotThrow() {
        assertDoesNotThrow(() -> action.end(interpretationContext, "anyElementName"));
    }

    /**
     * Parameterised test that covers all combinations of {@code null} / non‑null
     * arguments described in the JSON test‑case specification.
     *
     * <ul>
     *   <li>Both arguments non‑null – normal usage.</li>
     *   <li>Null {@code ec} – the method must tolerate a missing context.</li>
     *   <li>Null {@code name} – the method must tolerate a missing element name.</li>
     *   <li>Both arguments null – extreme edge case.</li>
     * </ul>
     *
     * For each case we assert that no {@link ActionException} (or any other
     * exception) is thrown and that the method does not interact with any of the
     * mocked collaborators.
     */
    @ParameterizedTest(name = "[{index}] ec={0}, name={1}")
    @MethodSource("provideEndParameters")
    void end_ShouldNeverThrowNorInteract(SaxEventInterpretationContext ec, String name) {
        // The method under test must complete silently.
        assertDoesNotThrow(() -> action.end(ec, name));
        // Verify that the method does not touch any of the mocked collaborators.
        // This holds even when {@code ec} is null because the method body is empty.
        Mockito.verifyNoInteractions(mockContext, mockInterpreter);
    }
}
