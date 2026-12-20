package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertAll;

@ExtendWith(MockitoExtension.class)
class NOPAction_end_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    private NOPAction action;

    private SaxEventInterpretationContext ec;

    @BeforeEach
    void setupBeforeEach() {
        // Create the object under test.
        action = new NOPAction();
        // Build a real SaxEventInterpretationContext that wraps the mocked
        // collaborators. This mirrors how the class would be used in production.
        ec = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Supplies the four combinations of arguments required by the test cases.
     *
     * @return a stream of {@link Arguments} where each entry contains the
     *         {@code SaxEventInterpretationContext} (or {@code null}) and the
     *         element name (or {@code null}).
     */
    Stream<org.junit.jupiter.params.provider.Arguments> provideEndParameters() {
        // Normal case – both arguments non‑null.
        SaxEventInterpretationContext realEc = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        // Null context case.
        SaxEventInterpretationContext nullEc = null;
        // Null name case.
        String nullName = null;
        // Normal name.
        String validName = "validElement";
        return Stream.of(// 1. Standard case: both parameters non‑null.
        org.junit.jupiter.params.provider.Arguments.of(realEc, validName), // 2. Edge case: null SaxEventInterpretationContext.
        org.junit.jupiter.params.provider.Arguments.of(nullEc, validName), // 3. Edge case: null element name.
        org.junit.jupiter.params.provider.Arguments.of(realEc, nullName), // 4. Extreme edge case: both parameters null.
        org.junit.jupiter.params.provider.Arguments.of(nullEc, nullName));
    }

    // -----------------------------------------------------------------------
    @Test
    void endShouldDoNothingAndNotInteractWithContext() {
        // The method is expected to be a no‑op, therefore we simply assert that
        // it completes without throwing and that none of the mocked collaborators
        // are touched.
        assertDoesNotThrow(() -> action.end(ec, "anyElementName"));
        // Verify that the mocks have not been interacted with.
        verifyNoInteractions(mockContext, mockInterpreter);
    }

    /**
     * Executes {@link NOPAction#end(SaxEventInterpretationContext, String)} with all
     * combinations of parameters defined in {@link #provideEndParameters()}.
     *
     * <p>The assertions are two‑fold:</p>
     * <ol>
     *   <li>the call must complete without throwing any exception;</li>
     *   <li>the mocked collaborators must remain untouched (no interactions).</li>
     * </ol>
     *
     * @param context the {@link SaxEventInterpretationContext} supplied to the method,
     *                possibly {@code null}.
     * @param name    the element name supplied to the method, possibly {@code null}.
     */
    @ParameterizedTest(name = "[{index}] ec={0}, name={1}")
    @MethodSource("provideEndParameters")
    void endShouldDoNothingRegardlessOfArguments(SaxEventInterpretationContext context, String name) {
        // The method is a no‑op; we only need to ensure it does not throw.
        assertDoesNotThrow(() -> action.end(context, name));
        // Verify that none of the collaborators were touched. This holds even
        // when the context argument itself is null because the method never
        // dereferences it.
        assertAll(() -> verifyNoInteractions(mockContext, mockInterpreter));
    }
}
