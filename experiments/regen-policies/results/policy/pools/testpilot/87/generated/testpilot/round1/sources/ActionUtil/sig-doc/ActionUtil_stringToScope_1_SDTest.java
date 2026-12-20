package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;
import static org.junit.Assert.*;

public class ActionUtil_stringToScope_1_SDTest {

    @Test
    public void testStringToScope() {
        // default handling (null, empty, unknown)
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(null));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope(""));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("   "));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("unknown"));

        // explicit values, case‑insensitive
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("local"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LOCAL"));
        assertEquals(Scope.LOCAL, ActionUtil.stringToScope("LoCaL"));

        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("context"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CONTEXT"));
        assertEquals(Scope.CONTEXT, ActionUtil.stringToScope("CoNtExT"));

        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("system"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SYSTEM"));
        assertEquals(Scope.SYSTEM, ActionUtil.stringToScope("SyStEm"));
    }
}
