package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TimestampAction action = new TimestampAction();

        // Mock the Attributes object to return specific values for the expected attribute names
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("key")).thenReturn("myKey");
        Mockito.when(attrs.getValue("datePattern")).thenReturn("yyyy-MM-dd HH:mm:ss");
        Mockito.when(attrs.getValue("timeZone")).thenReturn("UTC");

        // Mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        Model model = action.buildCurrentModel(ctx, "timestamp", attrs);

        // Assert
        assertThat("Returned model should be a TimestampModel", model, instanceOf(TimestampModel.class));

        TimestampModel tsModel = (TimestampModel) model;
        assertThat(tsModel.getKey(), is("myKey"));
        assertThat(tsModel.getDatePattern(), is("yyyy-MM-dd HH:mm:ss"));
        assertThat(tsModel.getTimeZone(), is("UTC"));
    }
}
