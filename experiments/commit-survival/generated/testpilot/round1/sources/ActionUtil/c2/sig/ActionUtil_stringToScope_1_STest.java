package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ActionUtil_stringToScope_1_STest {

    @Test
    public void testStringToScope() {
        // null input should default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));

        // case‑insensitive matching for each valid scope
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("Context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));

        // invalid value must result in IllegalArgumentException
        try {
            ActionUtil.stringToScope("invalidScope");
            fail("Expected IllegalArgumentException for an unknown scope string");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
