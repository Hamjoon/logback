package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_7_SBTest {

    @Test
    public void testHashCode() {
        // -------------------------------------------------
        // 1. All fields are null – the result must be 0.
        // -------------------------------------------------
        Node allNull = new Node(null, null);
        allNull.defaultPart = null;
        allNull.next = null;
        assertEquals("When all fields are null the hashCode must be 0", 0, allNull.hashCode());

        // -------------------------------------------------
        // 2. Only payload is non‑null.
        // -------------------------------------------------
        Node onlyPayload = new Node(null, "payload");
        onlyPayload.defaultPart = null;
        onlyPayload.next = null;
        int expectedOnlyPayload = 0;
        // type is null → 0
        expectedOnlyPayload = 31 * expectedOnlyPayload + "payload".hashCode(); // payload
        expectedOnlyPayload = 31 * expectedOnlyPayload + 0;                     // defaultPart null
        expectedOnlyPayload = 31 * expectedOnlyPayload + 0;                     // next null
        assertEquals("HashCode with only payload set", expectedOnlyPayload, onlyPayload.hashCode());

        // -------------------------------------------------
        // 3. payload and a non‑null defaultPart (which itself has only payload).
        // -------------------------------------------------
        Node defaultPart = new Node(null, "def");
        defaultPart.defaultPart = null;
        defaultPart.next = null;

        Node complex = new Node(null, "payload");
        complex.defaultPart = defaultPart;
        complex.next = null;

        // compute expected hashCode step by step, mirroring Node#hashCode()
        int expectedComplex = 0;                                            // type == null
        expectedComplex = 31 * expectedComplex + "payload".hashCode();     // payload
        expectedComplex = 31 * expectedComplex + defaultPart.hashCode();   // defaultPart
        expectedComplex = 31 * expectedComplex + 0;                       // next == null
        assertEquals("HashCode with payload and a non‑null defaultPart",
                expectedComplex, complex.hashCode());

        // -------------------------------------------------
        // 4. All fields non‑null (type left null because the enum is not needed for the contract).
        // -------------------------------------------------
        Node next = new Node(null, "next");
        next.defaultPart = null;
        next.next = null;

        Node full = new Node(null, "payload");
        full.defaultPart = defaultPart;
        full.next = next;

        int expectedFull = 0;
        expectedFull = 31 * expectedFull + "payload".hashCode();          // payload
        expectedFull = 31 * expectedFull + defaultPart.hashCode();       // defaultPart
        expectedFull = 31 * expectedFull + next.hashCode();              // next
        assertEquals("HashCode with payload, defaultPart and next",
                expectedFull, full.hashCode());
    }
}
