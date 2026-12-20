package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit test for {@link SaxEventInterpreter#callBeginAction(Action, String, Attributes)}.
 *
 * <p>The test verifies two behaviours:
 * <ul>
 *   <li>When a non‑null {@link Action} is supplied, its {@code begin} method is invoked with the
 *       interpreter's {@link SaxEventInterpretationContext}, the supplied tag name and the supplied
 *       {@link Attributes}.</li>
 *   <li>When a {@code null} action is supplied, the method returns silently without throwing an
 *       exception.</li>
 * </ul>
 *
 * <p>The test uses Mockito to create mock objects for {@link Context}, {@link Action},
 * {@link Attributes}, {@link RuleStore}, {@link ElementPath} and {@link SaxEvent}.
 */
public class SaxEventInterpreter_callBeginAction_13_STest {

    @Test
    public void testCallBeginAction() {
        // -----------------------------------------------------------------
        // Arrange – create the interpreter with all required constructor args
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext,
                mockRuleStore,
                mockElementPath,
                emptyEventList);

        // Mock Action and Attributes for the positive test case
        Action mockAction = Mockito.mock(Action.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String tagName = "sampleTag";

        // --------------------------------------------------------------
        // Act – invoke callBeginAction with a non‑null Action instance
        // --------------------------------------------------------------
        interpreter.callBeginAction(mockAction, tagName, mockAttributes);

        // -----------------------------------------------------------------
        // Assert – verify that Action.begin was called exactly once with the
        // expected arguments (any SaxEventInterpretationContext, tagName, attrs)
        // -----------------------------------------------------------------
        Mockito.verify(mockAction, Mockito.times(1))
                .begin(Mockito.any(SaxEventInterpretationContext.class),
                       Mockito.eq(tagName),
                       Mockito.eq(mockAttributes));

        // --------------------------------------------------------------
        // Act & Assert – invoking with a null Action must not throw any exception
        // --------------------------------------------------------------
        interpreter.callBeginAction(null, tagName, mockAttributes);
        // If no exception is thrown the test passes for this branch.
    }
}
