package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_STest {

    @Test
    public void testGetTagName() throws Exception {
        // SaxEventInterpreter has a public constructor that requires four arguments:
        // Context, RuleStore, ElementPath and List<SaxEvent>.
        // For the purpose of this test we can safely pass null for the optional
        // RuleStore and ElementPath and an empty list for the SaxEvent collection.
        List<SaxEvent> emptyEventList = Collections.emptyList();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                new ContextBase(),
                null,               // RuleStore – not needed for this test
                null,               // ElementPath – not needed for this test
                emptyEventList      // List<SaxEvent>
        );

        // Access the (package‑private / protected) getTagName method via reflection
        Method getTagNameMethod = SaxEventInterpreter.class.getDeclaredMethod(
                "getTagName", String.class, String.class);
        getTagNameMethod.setAccessible(true);

        // 1. When localName is non‑empty, it should be returned, ignoring qName
        String tag1 = (String) getTagNameMethod.invoke(interpreter, "localName", "qNameIgnored");
        assertEquals("localName", tag1);

        // 2. When localName is empty, qName should be returned
        String tag2 = (String) getTagNameMethod.invoke(interpreter, "", "qNameUsed");
        assertEquals("qNameUsed", tag2);

        // 3. When localName is null, qName should also be returned
        String tag3 = (String) getTagNameMethod.invoke(interpreter, null, "qNameWhenLocalNull");
        assertEquals("qNameWhenLocalNull", tag3);
    }
}
