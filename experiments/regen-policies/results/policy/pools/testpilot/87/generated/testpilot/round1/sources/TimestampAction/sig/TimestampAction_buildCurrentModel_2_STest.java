package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class TimestampAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the Attributes to return a specific pattern
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn("yyyy-MM-dd");

        // Mock the interpretation context (not used by the method under test)
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Instance of the class under test
        TimestampAction action = new TimestampAction();

        // Act: invoke the protected method (accessible because the test class is in the same package)
        Model model = action.buildCurrentModel(ctx, "timestamp", attrs);

        // Assert: the returned model should be a TimestampModel with the expected pattern
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("Pattern should be set from the attribute", "yyyy-MM-dd", tsModel.getPattern());
    }
}
