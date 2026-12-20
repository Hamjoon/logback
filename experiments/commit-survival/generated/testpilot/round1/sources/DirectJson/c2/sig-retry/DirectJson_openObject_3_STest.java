package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;

/**
 * Tests for {@link DirectJson#openObject(String)}.
 *
 * The {@code DirectJson} class writes JSON fragments directly to a {@link java.io.Writer}.
 * The {@code openObject(String)} method should:
 * <ul>
 *   <li>write a plain opening brace when the supplied name is {@code null} or empty, and</li>
 *   <li>write a quoted field name followed by a colon and an opening brace when a non‑null name is supplied.</li>
 * </ul>
 *
 * This single test method verifies both behaviours.
 */
public class DirectJson_openObject_3_STest {

    @Test
    public void testOpenObject() throws Exception {
        // 1. When the name is null we expect a plain opening brace.
        StringWriter swNull = new StringWriter();
        DirectJson djNull = new DirectJson();
        djNull.setWriter(swNull);
        djNull.openObject(null);
        assertEquals("{", swNull.toString());

        // 2. When a non‑null name is supplied we expect a quoted name,
        //    a colon and an opening brace.
        StringWriter swName = new StringWriter();
        DirectJson djName = new DirectJson();
        djName.setWriter(swName);
        djName.openObject("myObject");
        assertEquals("\"myObject\":{", swName.toString());

        // 3. An empty string should be treated like a null name (plain brace).
        StringWriter swEmpty = new StringWriter();
        DirectJson djEmpty = new DirectJson();
        djEmpty.setWriter(swEmpty);
        djEmpty.openObject("");
        assertEquals("{", swEmpty.toString());
    }
}
