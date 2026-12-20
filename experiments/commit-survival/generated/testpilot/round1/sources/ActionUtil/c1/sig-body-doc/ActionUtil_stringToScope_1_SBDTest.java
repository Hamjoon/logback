package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBDTest {

    @Test
    public void testStringToScope() {
        // exact matches (case‑sensitive)
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL")); // not a special case, falls back to LOCAL

        // case‑insensitive matches
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));

        // unknown or empty strings default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("unknown"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }
}
