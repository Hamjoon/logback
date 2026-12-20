package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimestampAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange – mock the SaxEventInterpretationContext (not used by the method) and the Attributes
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("key")).thenReturn("myKey");
        Mockito.when(attrs.getValue("datePattern")).thenReturn("yyyy-MM-dd");
        Mockito.when(attrs.getValue("timeZone")).thenReturn("UTC");

        // Act – invoke the protected method via reflection (JUnit can access protected members directly)
        TimestampAction action = new TimestampAction();
        Model model = action.buildCurrentModel(ctx, "timestamp", attrs);

        // Assert – the returned model must be a TimestampModel with the expected properties
        assertTrue("Returned model should be a TimestampModel", model instanceof TimestampModel);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy-MM-dd", tsModel.getDatePattern());

        // The TimestampModel in this version does not expose a public getTimeZone() method.
        // Use reflection to verify the private 'timeZone' field value.
        Field tzField = TimestampModel.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        String actualTimeZone = (String) tzField.get(tsModel);
        assertEquals("UTC", actualTimeZone);
    }
}
