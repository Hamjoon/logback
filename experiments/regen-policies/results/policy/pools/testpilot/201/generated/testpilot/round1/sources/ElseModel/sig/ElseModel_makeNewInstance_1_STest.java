package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ElseModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an ElseModel instance
        ElseModel original = new ElseModel();

        // Act: invoke the protected makeNewInstance() method (accessible because the test is in the same package)
        Model newInstance = original.makeNewInstance();

        // Assert: a new instance is returned, it is not the same object, and it is of type ElseModel
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        assertThat("Returned object should be an instance of ElseModel", newInstance, Matchers.instanceOf(ElseModel.class));
    }
}
