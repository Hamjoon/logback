package ch.qos.logback.core.util;

import org.junit.Test;

import java.io.StringWriter;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DirectJson_writeSep_12_STest {

    @Test
    public void testWriteSep() throws Exception {
        // -------------------------------------------------
        // 1. When no separator is required, writeSep() must write nothing.
        // -------------------------------------------------
        StringWriter swNoSep = new StringWriter();
        DirectJson jsonNoSep = new DirectJson();               // use the no‑arg constructor
        setWriter(jsonNoSep, swNoSep);                       // inject the StringWriter
        setNeedSep(jsonNoSep, false);                        // force internal state to “no separator needed”
        jsonNoSep.writeSep();
        assertEquals("Expected no output when separator is not needed", "", swNoSep.toString());

        // -------------------------------------------------
        // 2. When a separator is required, writeSep() must write a comma.
        // -------------------------------------------------
        StringWriter swWithSep = new StringWriter();
        DirectJson jsonWithSep = new DirectJson();            // use the no‑arg constructor
        setWriter(jsonWithSep, swWithSep);                    // inject the StringWriter
        setNeedSep(jsonWithSep, true);                        // force internal state to “separator needed”
        jsonWithSep.writeSep();
        assertEquals("Expected a single comma when separator is needed", ",", swWithSep.toString());
    }

    /**
     * DirectJson keeps a private boolean flag that indicates whether a separator (',')
     * must be written before the next value.  The exact field name differs between
     * Logback versions (e.g., {@code needSep} or {@code first}).  This helper uses
     * reflection to locate the field and set its value.
     */
    private static void setNeedSep(DirectJson instance, boolean value) throws Exception {
        Field f;
        try {
            f = DirectJson.class.getDeclaredField("needSep");
        } catch (NoSuchFieldException e1) {
            try {
                f = DirectJson.class.getDeclaredField("first");
            } catch (NoSuchFieldException e2) {
                // If neither field exists, re‑throw the original exception – the test cannot proceed.
                throw e1;
            }
        }
        f.setAccessible(true);
        f.setBoolean(instance, value);
    }

    /**
     * DirectJson writes to a {@link java.io.Writer} stored in a private field.
     * The field name may vary between Logback versions (commonly {@code out}
     * or {@code writer}).  This helper locates the field via reflection and
     * injects the supplied {@link StringWriter} so that the test can capture the
     * output.
     */
    private static void setWriter(DirectJson instance, StringWriter writer) throws Exception {
        Field f;
        try {
            f = DirectJson.class.getDeclaredField("out");
        } catch (NoSuchFieldException e1) {
            try {
                f = DirectJson.class.getDeclaredField("writer");
            } catch (NoSuchFieldException e2) {
                // If neither field exists, re‑throw the original exception – the test cannot proceed.
                throw e1;
            }
        }
        f.setAccessible(true);
        f.set(instance, writer);
    }
}
