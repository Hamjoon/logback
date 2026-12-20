package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.joran.event.SaxEvent;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpreter_getSaxEventInterpretationContext_Test {

    @Mock
    Context mockContext;

    @Mock
    RuleStore mockRuleStore;

    private ElementPath elementPath;

    private List<SaxEvent> emptySaxEventList;

    @BeforeEach
    void setupBeforeEach() {
        // ElementPath has a public no‑arg constructor.
        elementPath = new ElementPath();
        // An empty list of SaxEvent is sufficient – the method under test does not
        // depend on the content of this list.
        emptySaxEventList = new ArrayList<>();
    }

    @Test
    void getSaxEventInterpretationContext_returnsNonNullAndSingletonInstance() {
        // GIVEN: a freshly constructed SaxEventInterpreter with mocked dependencies
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, emptySaxEventList);
        // WHEN: the focal method is invoked twice
        SaxEventInterpretationContext ctxFirstCall = interpreter.getSaxEventInterpretationContext();
        SaxEventInterpretationContext ctxSecondCall = interpreter.getSaxEventInterpretationContext();
        // THEN: the returned object is non‑null and the same instance each time
        assertNotNull(ctxFirstCall, "Interpretation context should not be null");
        assertSame(ctxFirstCall, ctxSecondCall, "Subsequent calls should return the same instance");
    }

    /**
     * Verify that {@code getSaxEventInterpretationContext()} returns {@code null}
     * when the internal {@code interpretationContext} field is {@code null}.
     * <p>
     * The public constructor does not allow passing a {@code null}
     * {@code SaxEventInterpretationContext}, therefore we use reflection to
     * forcibly set the private final field to {@code null} after construction.
     * This mimics the edge‑case described in the test specification.
     */
    @Test
    void getSaxEventInterpretationContext_returnsNullWhenFieldIsNull() throws Exception {
        // GIVEN: a normal interpreter instance
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext, mockRuleStore, elementPath, emptySaxEventList);
        // AND: the private final field 'interpretationContext' is set to null via reflection
        Field field = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        field.setAccessible(true);
        // break the invariant for testing purposes
        field.set(interpreter, null);
        // WHEN: the focal method is called
        SaxEventInterpretationContext result = interpreter.getSaxEventInterpretationContext();
        // THEN: the method should simply return null without throwing
        assertNull(result, "Interpretation context should be null when the internal field is null");
    }
}