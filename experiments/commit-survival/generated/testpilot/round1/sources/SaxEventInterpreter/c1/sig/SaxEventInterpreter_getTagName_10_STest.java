package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getTagName_10_STest {

    @Test
    public void testGetTagName() throws Exception {
        // Create a concrete instance of SaxEventInterpreter (it has a public constructor)
        SaxEventInterpreter interpreter = new SaxEventInterpreter(new ContextBase());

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
