import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import java.lang.reflect.Field;
import java.util.Stack;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NOPAction_end_Test {

//     private NOPAction nopAction;

    /**
     * A concrete subclass of {@link SaxEventInterpretationContext} that throws
     * if {@code addInstance} is ever called. Used to ensure the action never
     * invokes that method.
     */
//     class SubContext extends SaxEventInterpretationContext {

//         @Override
//         public void addInstance(Object o) {
//             throw new IllegalStateException("addInstance should not be called");
//         }
    }

    /**
     * A concrete subclass of {@link SaxEventInterpretationContext} that throws
     * if {@code addInstance} is ever called. Used to ensure the action never
     * invokes that method.
     */
//     class LocalSubContext extends SaxEventInterpretationContext {

//         @Override
//         public void addInstance(Object o) {
//             throw new IllegalStateException("addInstance should not be called");
//         }
    }

    /**
     * A concrete subclass of {@link SaxEventInterpretationContext} that throws
     * if {@code addInstance} is ever called. Used to ensure the action never
     * invokes that method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
//         nopAction = new NOPAction();
    }

    private static Stream<Arguments> provideNullAndEmptyParameters() {
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        return Stream.of(Arguments.of(mockEc, "someElement"), Arguments.of(null, "someElement"), Arguments.of(mockEc, null), Arguments.of(null, null), Arguments.of(mockEc, ""), Arguments.of(mockEc, "   "));
    }

    @Test
    void end_ShouldDoNothing_WhenContextIsMocked(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN
        String elementName = "anyElement";
        // WHEN
        nopAction.end(mockEc, elementName);
        // THEN
        verifyNoInteractions(mockEc);
    }

    @Test
    void end_ShouldDoNothing_WhenContextIsNull() {
        // GIVEN
        String elementName = "nullContextElement";
        // WHEN / THEN
        assertDoesNotThrow(() -> nopAction.end(null, elementName));
    }

    @Test
    void end_ShouldDoNothing_WhenNameIsNull(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN
        String elementName = null;
        // WHEN
        nopAction.end(mockEc, elementName);
        // THEN
        verifyNoInteractions(mockEc);
    }

    @Test
    void end_ShouldDoNothing_WithContextThatThrowsOnAnyCall(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN: a mock that throws RuntimeException on *any* method call.
        SaxEventInterpretationContext explodingContext = mock(SaxEventInterpretationContext.class, invocation -> {
            throw new RuntimeException("Unexpected interaction");
        });
        // WHEN / THEN: the method must not trigger the exception.
        assertDoesNotThrow(() -> nopAction.end(explodingContext, "someElement"));
    }

//     @Test
//     void end_ShouldDoNothing_WithRealContextHavingNonEmptyObjectStack() throws Exception {
//         // GIVEN: a real SaxEventInterpretationContext with a pre‑populated objectStack.
//         SaxEventInterpretationContext realContext = new SaxEventInterpretationContext();
//         // Use reflection to access the private Stack field (named "objectStack").
//         Field stackField = SaxEventInterpretationContext.class.getDeclaredField("objectStack");
//         stackField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Stack<Object> stack = (Stack<Object>) stackField.get(realContext);
//         // Populate the stack with three dummy objects.
//         stack.push(new Object());
//         stack.push(new Object());
//         stack.push(new Object());
//         int sizeBefore = stack.size();
//         // WHEN
//         nopAction.end(realContext, "someElement");
//         // THEN: size must stay unchanged and no exception thrown.
//         int sizeAfter = stack.size();
//         assertEquals(sizeBefore, sizeAfter, "NOPAction.end must not modify the objectStack of the context");
//     }

    @Test
    void end_ShouldDoNothing_WithEmptyElementName(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN
        String emptyName = "";
        // WHEN
        nopAction.end(mockEc, emptyName);
        // THEN
        verifyNoInteractions(mockEc);
    }

    @Test
    void end_ShouldDoNothing_WithWhitespaceElementName(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN
        String whitespaceName = "   ";
        // WHEN
        nopAction.end(mockEc, whitespaceName);
        // THEN
        verifyNoInteractions(mockEc);
    }

    @Test
    void end_ShouldDoNothing_WithVeryLongElementName(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN a 10,000‑character string.
        StringBuilder sb = new StringBuilder(10000);
        for (int i = 0; i < 10000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        // WHEN
        nopAction.end(mockEc, longName);
        // THEN
        verifyNoInteractions(mockEc);
    }

    @Test
    void end_ShouldDoNothing_WithSubclassOfContext() {
        // GIVEN: a custom subclass that overrides a method to fail if called.
        SaxEventInterpretationContext subContext = new LocalSubContext();
        // WHEN / THEN: no exception must be thrown, confirming overridden methods are not invoked.
        assertDoesNotThrow(() -> nopAction.end(subContext, "subclassElement"));
    }

    @Test
    void end_ShouldBeIdempotent_WhenCalledTwice(@Mock SaxEventInterpretationContext mockEc) {
        // GIVEN
        String elementName = "repeatedCall";
        // WHEN: call twice.
        nopAction.end(mockEc, elementName);
        nopAction.end(mockEc, elementName);
        // THEN: still no interaction.
        verifyNoInteractions(mockEc);
    }

    @ParameterizedTest(name = "[{index}] ec={0}, name={1}")
    @MethodSource("provideNullAndEmptyParameters")
    void end_ShouldDoNothing_WithVariousParameterCombinations(SaxEventInterpretationContext ec, String name) {
        // WHEN / THEN: method must complete without throwing and without interacting.
        assertDoesNotThrow(() -> nopAction.end(ec, name));
        if (ec != null) {
            verifyNoInteractions(ec);
        }
    }
}