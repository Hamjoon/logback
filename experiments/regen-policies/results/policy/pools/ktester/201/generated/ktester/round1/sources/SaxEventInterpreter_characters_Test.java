package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Stack;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_characters_Test {

    // -------------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    @Mock
    Action mockAction;

    SaxEventInterpreter interpreter;

    private static class BodyTestCase {

        final String description;

        // may be null
        final String text;

        // may be null
        final Locator locator;

        final boolean expectBodyCall;

        // only relevant when expectBodyCall == true
        final String expectedBody;

        BodyTestCase(String description, String text, Locator locator, boolean expectBodyCall, String expectedBody) {
            this.description = description;
            this.text = text;
            this.locator = locator;
            this.expectBodyCall = expectBodyCall;
            this.expectedBody = expectedBody;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The interpreter does not need any real RuleStore or Context for the
        // characters() method – mocks are sufficient.
        List<SaxEvent> emptyEventList = new ArrayList<>();
        interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, new ElementPath(), emptyEventList);
        // The actionStack field has package‑private visibility, therefore the
        // test class (which lives in the same package) can push a mock Action
        // directly onto the stack.
        interpreter.actionStack.push(mockAction);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the stack to avoid cross‑test contamination
        interpreter.actionStack.clear();
    }

    static Stream<BodyTestCase> bodyCasesProvider() {
        Locator loc1 = mock(Locator.class);
        Locator loc2 = mock(Locator.class);
        Locator loc3 = mock(Locator.class);
        Locator loc4 = mock(Locator.class);
        Locator loc5 = mock(Locator.class);
        return Stream.of(// null body
        new BodyTestCase("null body", null, loc1, false, null), // empty string body
        new BodyTestCase("empty body", "", loc2, false, null), // whitespace only body
        new BodyTestCase("whitespace only body", "   \t  \n  ", loc3, false, null), // non‑empty body without surrounding whitespace
        new BodyTestCase("non‑empty body without whitespace", "HelloWorld", loc4, true, "HelloWorld"), // body with leading/trailing whitespace (needs trimming)
        new BodyTestCase("body with leading/trailing whitespace", "   trimmed content   ", loc5, true, "trimmed content"));
    }

    /**
     * Helper that creates a {@link BodyEvent} via reflection.
     */
    private static BodyEvent newBodyEvent(String body, Locator locator) {
        try {
            Class<?> clazz = Class.forName("ch.qos.logback.core.joran.event.BodyEvent");
            Constructor<?> ctor = clazz.getDeclaredConstructor(String.class, Locator.class);
            ctor.setAccessible(true);
            return (BodyEvent) ctor.newInstance(body, locator);
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate BodyEvent via reflection", e);
        }
    }

//     @Test
//     void characters_whenBodyIsNull_shouldNotInvokeActionBody() {
//         // given
//         BodyEvent be = newBodyEvent(null, null);
//         // when
//         interpreter.characters(be);
//         // then
//         verify(mockAction, never()).body(any(), anyString());
//     }

//     @Test
//     void characters_whenBodyIsBlankAfterTrim_shouldNotInvokeActionBody() {
//         // given
//         BodyEvent be = newBodyEvent("   \n\t  ", null);
//         // when
//         interpreter.characters(be);
//         // then
//         verify(mockAction, never()).body(any(), anyString());
//     }

//     @Test
//     void characters_whenBodyHasContent_shouldInvokeActionBodyWithTrimmedText() {
//         // given
//         String raw = "   hello world   ";
//         BodyEvent be = newBodyEvent(raw, null);
//         String expected = raw.trim();
//         // when
//         interpreter.characters(be);
//         // then
//         verify(mockAction, times(1)).body(any(), eq(expected));
//     }

    // -------------------------------------------------------------------------
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("bodyCasesProvider")
//     void characters_variousBodyScenarios(BodyTestCase tc) {
//         // given
//         BodyEvent be = newBodyEvent(tc.text, tc.locator);
//         // when
//         interpreter.characters(be);
//         // then
//         // Verify that the locator was stored
//         assertSame(tc.locator, interpreter.getLocator(), "setDocumentLocator should store the provided locator");
//         if (tc.expectBodyCall) {
//             // The interpreter should forward the trimmed body to the action
//             verify(mockAction, times(1)).body(any(), eq(tc.expectedBody));
//         } else {
//             // No body call expected for null / empty / whitespace‑only bodies
//             verify(mockAction, never()).body(any(), anyString());
//         }
//     }

    // -------------------------------------------------------------------------
    @Test
    void characters_actionStackPeekReturnsNull() {
        // given – replace the top of the stack with a null entry
        // remove the mockAction added in @BeforeEach
        interpreter.actionStack.pop();
        // push explicit null
        interpreter.actionStack.push(null);
        Locator mockLocator = mock(Locator.class);
        BodyEvent be = newBodyEvent("valid", mockLocator);
        // when – the method should *not* throw NPE even though the applicable
        // action is null
        assertDoesNotThrow(() -> interpreter.characters(be), "characters should tolerate a null action on the stack");
        // then – verify locator handling and that no body method was invoked
        assertSame(mockLocator, interpreter.getLocator(), "setDocumentLocator should still be called");
        // Since the applicable action is null, there is nothing to verify on the
        // mockAction; we just ensure that no interaction with the mock happened.
        verifyNoInteractions(mockAction);
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_actionStackEmptyThrowsException() {
        // given – clear the stack completely
        interpreter.actionStack.clear();
        Locator mockLocator = mock(Locator.class);
        BodyEvent be = newBodyEvent("any", mockLocator);
        // when / then – peek() should throw EmptyStackException which propagates
        assertThrows(java.util.EmptyStackException.class, () -> interpreter.characters(be), "characters should propagate EmptyStackException when the stack is empty");
    }

    // -------------------------------------------------------------------------
    @Test
    void characters_nullBodyEvent() {
        // when / then
        assertThrows(NullPointerException.class, () -> interpreter.characters(null), "Passing a null BodyEvent should result in NPE");
    }
}