package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedComponentModel#toString()}.
 */
public class NamedComponentModel_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a model that actually has a "clazz" property
        // AppenderModel extends NamedComponentModel and provides setClazz(String)
        AppenderModel model = new AppenderModel();
        model.setName("myAppender");
        model.setClazz("ch.qos.logback.core.AppenderBase");

        // Act: obtain the string representation
        String result = model.toString();

        // Assert: the result should contain the values we set
        assertThat("toString() should contain the component name",
                result, Matchers.containsString("myAppender"));
        assertThat("toString() should contain the component class",
                result, Matchers.containsString("ch.qos.logback.core.AppenderBase"));

        // Additionally, verify that the string starts with the simple class name of the base model
        assertThat("toString() should start with the simple class name",
                result, Matchers.startsWith(NamedComponentModel.class.getSimpleName()));
    }
}
