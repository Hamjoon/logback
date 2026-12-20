package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;

import static org.junit.Assert.*;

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

        // an unknown scope string does not throw an exception; it returns null
        assertNull("Unknown scope strings should be mapped to null", ActionUtil.stringToScope("invalidScope"));
    }
}
