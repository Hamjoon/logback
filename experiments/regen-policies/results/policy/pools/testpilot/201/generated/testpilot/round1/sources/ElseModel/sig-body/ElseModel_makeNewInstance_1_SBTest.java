// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model.conditional;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElseModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ElseModel instance
        ElseModel original = new ElseModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        ElseModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, a distinct object, and of type ElseModel
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
        assertTrue("Returned object should be an instance of ElseModel", newInstance instanceof ElseModel);
    }
}
