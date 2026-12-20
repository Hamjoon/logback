package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBTest {

    @Test
    public void testStringToScope() {
        // SYSTEM scope (case‑insensitive)
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        // CONTEXT scope (case‑insensitive)
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // Anything else should fall back to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));   // explicit LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("foo"));     // unknown string
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));        // empty string
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));      // null input
    }
}
