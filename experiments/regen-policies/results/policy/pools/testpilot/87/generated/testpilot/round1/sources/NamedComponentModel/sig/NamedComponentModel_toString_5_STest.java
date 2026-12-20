package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NamedComponentModel#toString()}.
 */
public class NamedComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a model and populate its fields
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myAppender");
        model.setClazz("ch.qos.logback.core.AppenderBase");

        // Act: obtain the string representation
        String result = model.toString();

        // Assert: the result should contain the values we set
        assertThat("toString() should contain the component name",
                result, Matchers.containsString("myAppender"));
        assertThat("toString() should contain the component class",
                result, Matchers.containsString("ch.qos.logback.core.AppenderBase"));

        // Additionally, verify that the string starts with the simple class name
        assertThat("toString() should start with the simple class name",
                result, Matchers.startsWith(NamedComponentModel.class.getSimpleName()));
    }
}
