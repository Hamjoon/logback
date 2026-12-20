package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_getRef_3_STest {

    @Test
    public void testGetRef() {
        // Create a fresh model – the reference should be null initially.
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        // Set a normal, non‑empty reference and verify it is returned unchanged.
        String normalRef = "myAppender";
        model.setRef(normalRef);
        assertEquals("Ref should match the value set", normalRef, model.getRef());

        // Set an empty string – the getter should return the empty string, not null.
        model.setRef("");
        assertEquals("Ref should be the empty string when set to \"\"", "", model.getRef());

        // Set a string containing whitespace – the getter should preserve it.
        String whitespaceRef = "  spaced  ";
        model.setRef(whitespaceRef);
        assertEquals("Ref should preserve whitespace", whitespaceRef, model.getRef());
    }
}
