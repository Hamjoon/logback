package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfModel_equals_11_STest {

    @Test
    public void testEquals() {
        // create mock Model instances for the three possible sub‑models
        Model condition = Mockito.mock(Model.class);
        Model thenModel = Mockito.mock(Model.class);
        Model elseModel = Mockito.mock(Model.class);

        // first IfModel instance
        IfModel if1 = new IfModel();
        if1.setCondition(condition);
        if1.setThen(thenModel);
        if1.setElse(elseModel);

        // second IfModel instance with the same sub‑models (should be equal)
        IfModel if2 = new IfModel();
        if2.setCondition(condition);
        if2.setThen(thenModel);
        if2.setElse(elseModel);

        // reflexive, symmetric and non‑null checks
        assertTrue(if1.equals(if1));          // reflexive
        assertTrue(if1.equals(if2));          // symmetric
        assertTrue(if2.equals(if1));
        assertFalse(if1.equals(null));        // null safety
        assertFalse(if1.equals("different")); // different type

        // a third instance that differs in the condition field (should not be equal)
        Model otherCondition = Mockito.mock(Model.class);
        IfModel if3 = new IfModel();
        if3.setCondition(otherCondition);
        if3.setThen(thenModel);
        if3.setElse(elseModel);

        assertFalse(if1.equals(if3));
    }
}
