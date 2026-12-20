package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_STest {

    @Test
    public void testStringToScope() {
        // null input defaults to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));

        // empty and whitespace also default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("   "));

        // case‑insensitive LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LoCaL"));

        // case‑insensitive CONTEXT
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // unknown value defaults to LOCAL (as per current implementation)
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("foo"));
    }
}
