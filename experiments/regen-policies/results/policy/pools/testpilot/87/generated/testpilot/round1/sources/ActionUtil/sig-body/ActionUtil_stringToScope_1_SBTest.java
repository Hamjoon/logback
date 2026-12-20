package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBTest {

    @Test
    public void testStringToScope() {
        // exact matches
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL")); // not explicitly checked, falls through to LOCAL

        // case‑insensitive matches
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));

        // unknown values default to LOCAL
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("UNKNOWN"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
    }
}
