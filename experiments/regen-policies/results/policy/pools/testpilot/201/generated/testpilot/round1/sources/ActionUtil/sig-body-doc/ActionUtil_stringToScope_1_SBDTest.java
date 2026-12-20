package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SBDTest {

    @Test
    public void testStringToScope() {
        // exact matches
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));

        // case‑insensitive matches
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(ActionUtil.Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
        assertEquals(ActionUtil.Scope.CONTEXT, ActionUtil.stringToScope("cOnTeXt"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("lOcAl"));

        // unknown or empty strings default to LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope("UNKNOWN"));
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(""));
        // null is treated as unknown – should also return LOCAL
        assertEquals(ActionUtil.Scope.LOCAL, ActionUtil.stringToScope(null));
    }
}
