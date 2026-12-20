package ch.qos.logback.core.model.conditional;

import org.junit.Test;

import static org.junit.Assert.*;

public class IfModel_equals_11_STest {

    @Test
    public void testEquals() {
        // simple string values that match the API of IfModel
        String condition = "condition‑expr";
        String thenPart = "then‑model";
        String elsePart = "else‑model";

        // first IfModel instance
        IfModel if1 = new IfModel();
        if1.setCondition(condition);
        if1.setThen(thenPart);
        if1.setElse(elsePart);

        // second IfModel instance with the same sub‑models (should be equal)
        IfModel if2 = new IfModel();
        if2.setCondition(condition);
        if2.setThen(thenPart);
        if2.setElse(elsePart);

        // reflexive, symmetric and non‑null checks
        assertTrue(if1.equals(if1));          // reflexive
        assertTrue(if1.equals(if2));          // symmetric
        assertTrue(if2.equals(if1));
        assertFalse(if1.equals(null));        // null safety
        assertFalse(if1.equals("different")); // different type

        // a third instance that differs in the condition field (should not be equal)
        String otherCondition = "different‑condition";
        IfModel if3 = new IfModel();
        if3.setCondition(otherCondition);
        if3.setThen(thenPart);
        if3.setElse(elsePart);

        assertFalse(if1.equals(if3));
    }
}
