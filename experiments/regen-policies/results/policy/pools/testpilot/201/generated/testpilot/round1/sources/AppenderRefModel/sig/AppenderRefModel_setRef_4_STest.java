// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.AppenderRefModel
// public void setRef(String ref)
public class AppenderRefModel_setRef_4_STest {

    @Test
    public void testSetRef() {
        // Arrange: create a fresh model instance
        AppenderRefModel model = new AppenderRefModel();

        // Act: set the reference name
        String expectedRef = "myAppender";
        model.setRef(expectedRef);

        // Assert: the getter should return the value that was set
        assertEquals("The ref property should be set to the provided value", expectedRef, model.getRef());
    }
}
