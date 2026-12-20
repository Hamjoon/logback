package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SDTest {

    @Test
    public void testStringToScope() {
        // null input should default to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));

        // exact match, lower case
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("local"));
        // case‑insensitive match
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LoCaL"));

        // context scope, lower case
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        // case‑insensitive match for context
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // system scope, lower case
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        // case‑insensitive match for system
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        // unknown value should fall back to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
    }
}
