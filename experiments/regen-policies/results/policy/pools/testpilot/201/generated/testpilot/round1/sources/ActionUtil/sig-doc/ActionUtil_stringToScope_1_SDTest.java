package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SDTest {

    @Test
    public void testStringToScope() {
        // null input defaults to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));

        // empty string defaults to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));

        // explicit LOCAL (case‑insensitive)
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LoCaL"));

        // CONTEXT (case‑insensitive)
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // SYSTEM (case‑insensitive)
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        // unknown values fall back to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("foo"));
    }
}
