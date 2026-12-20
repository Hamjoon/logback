package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_setRef_4_SBTest {

    @Test
    public void testSetRef() {
        // Arrange
        AppenderRefModel model = new AppenderRefModel();

        // Act & Assert – set a non‑null reference
        String refValue = "myAppender";
        model.setRef(refValue);
        assertEquals("The ref should be stored exactly as set", refValue, model.getRef());

        // Act & Assert – set a null reference
        model.setRef(null);
        assertNull("The ref should be null after setting null", model.getRef());

        // Act & Assert – set an empty string
        String emptyRef = "";
        model.setRef(emptyRef);
        assertEquals("The ref should accept empty strings", emptyRef, model.getRef());
    }
}
