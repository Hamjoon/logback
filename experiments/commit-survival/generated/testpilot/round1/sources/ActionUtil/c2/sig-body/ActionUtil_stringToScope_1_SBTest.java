package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBTest {

    @Test
    public void testStringToScope() {
        // SYSTEM scope (case‑insensitive)
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        // CONTEXT scope (case‑insensitive)
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // Anything else should map to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("foo"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }
}
