package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Model_isUnhandled_8_SBTest {

    @Test
    public void testIsUnhandled() {
        // Create a concrete subclass of Model to manipulate the protected 'handled' field.
        class TestModel extends Model {
            void setHandled(boolean handled) {
                this.handled = handled;
            }
        }

        TestModel model = new TestModel();

        // By default, 'handled' is false, so isUnhandled() should return true.
        assertTrue("Model should be unhandled when 'handled' is false by default", model.isUnhandled());

        // When we set 'handled' to true, isUnhandled() must return false.
        model.setHandled(true);
        assertFalse("Model should not be unhandled when 'handled' is true", model.isUnhandled());

        // Reset to false and verify again.
        model.setHandled(false);
        assertTrue("Model should be unhandled again after resetting 'handled' to false", model.isUnhandled());
    }
}
