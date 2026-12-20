package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBTest {

    @Test
    public void testStringToScope() {
        // exact match, case‑insensitive for SYSTEM
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));

        // exact match, case‑insensitive for CONTEXT
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        // any other value (including the literal "LOCAL") falls back to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("foo"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));

        // null is also treated as non‑matching and results in LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
    }
}
