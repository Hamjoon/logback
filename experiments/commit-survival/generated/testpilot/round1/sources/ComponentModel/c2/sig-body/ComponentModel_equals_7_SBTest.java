package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() {
        // Instances with the same non‑null className
        ComponentModel cm1 = new ComponentModel();
        ComponentModel cm2 = new ComponentModel();
        cm1.setClassName("com.example.Foo");
        cm2.setClassName("com.example.Foo");

        // Instance with a different className
        ComponentModel cmDiff = new ComponentModel();
        cmDiff.setClassName("com.example.Bar");

        // Instances with null className
        ComponentModel cmNull1 = new ComponentModel(); // className stays null
        ComponentModel cmNull2 = new ComponentModel(); // className stays null

        // Reflexive
        assertTrue(cm1.equals(cm1));

        // Null comparison
        assertFalse(cm1.equals(null));

        // Different type comparison
        assertFalse(cm1.equals("some string"));

        // Symmetric equality with same className
        assertTrue(cm1.equals(cm2));
        assertTrue(cm2.equals(cm1));

        // Inequality when className differs
        assertFalse(cm1.equals(cmDiff));
        assertFalse(cmDiff.equals(cm1));

        // Equality when both className fields are null
        assertTrue(cmNull1.equals(cmNull2));
        assertTrue(cmNull2.equals(cmNull1));
    }
}
