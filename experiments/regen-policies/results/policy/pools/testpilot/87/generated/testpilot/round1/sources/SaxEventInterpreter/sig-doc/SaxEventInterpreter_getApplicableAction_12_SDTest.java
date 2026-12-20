package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}.
 */
public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    @Test
    public void testGetApplicableAction() {
        // -----------------------------------------------------------------
        // 1. Build a SaxEventInterpreter and register a concrete Action for a
        //    known pattern.
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        Action dummyAction = new NOPAction();               // any concrete Action
        interpreter.addAction("configuration/appender", dummyAction);

        // -----------------------------------------------------------------
        // 2. Mock an ElementPath that represents the XML element hierarchy
        //    "configuration" -> "appender".
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ElementPath elementPath = Mockito.mock(ElementPath.class);
        List<String> pathElements = Arrays.asList("configuration", "appender");
        Mockito.when(elementPath.getElementPath()).thenReturn(pathElements);

        // -----------------------------------------------------------------
        // 3. Mock an Attributes instance (the interpreter does not inspect it
        //    for this simple pattern, so an empty mock is sufficient).
        // -----------------------------------------------------------------
        Attributes attributes = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        Action result = interpreter.getApplicableAction(elementPath, attributes);

        // -----------------------------------------------------------------
        // 5. Verify that the registered Action is returned.
        // -----------------------------------------------------------------
        assertSame("The interpreter should return the Action registered for the matching pattern",
                dummyAction, result);

        // -----------------------------------------------------------------
        // 6. Verify the fallback behaviour – when the path does not match any
        //    pattern the interpreter must return a NOPAction.
        // -----------------------------------------------------------------
        Mockito.when(elementPath.getElementPath()).thenReturn(Arrays.asList("configuration", "unknown"));
        Action fallbackResult = interpreter.getApplicableAction(elementPath, attributes);
        assertSame("When no pattern matches, a NOPAction must be returned",
                NOPAction.class, fallbackResult.getClass());
    }
}
