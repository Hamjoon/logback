package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@link IfModel#toString()} implementation.
 */
public class IfModel_toString_9_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create an IfModel with a test condition and a mocked child model.
        IfModel ifModel = new IfModel();
        String testCondition = "someCondition == true";

        // The current version of IfModel does not expose a public setter for the
        // test attribute nor a method to add children. Use reflection to set the
        // internal state required for the test.
        Field testField = IfModel.class.getDeclaredField("test");
        testField.setAccessible(true);
        testField.set(ifModel, testCondition);

        Model child = Mockito.mock(Model.class);
        Mockito.when(child.toString()).thenReturn("MockedChildModel");

        Field childrenField = IfModel.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Model> children = (List<Model>) childrenField.get(ifModel);
        children.add(child);

        // Act: obtain the string representation.
        String result = ifModel.toString();

        // Assert: the result should not be null and must contain the test condition
        // and the child's string representation.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the test condition",
                result, Matchers.containsString(testCondition));
        assertThat("toString() should contain the child's toString() output",
                result, Matchers.containsString("MockedChildModel"));
    }
}
