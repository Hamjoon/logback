package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class TimestampAction_buildCurrentModel_2_STest {

    /**
     * Tests that {@link TimestampAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates a {@link TimestampModel} whose properties reflect the supplied XML attributes.
     * The test covers both the case where a custom key is supplied and the case where the key
     * attribute is omitted (the default key should be used).
     */
    @Test
    public void testBuildCurrentModel() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – first scenario: all attributes supplied (including custom key)
        // --------------------------------------------------------------------
        Attributes attrsAll = Mockito.mock(Attributes.class);
        Mockito.when(attrsAll.getValue("pattern")).thenReturn("yyyy-MM-dd HH:mm:ss");
        Mockito.when(attrsAll.getValue("timeZone")).thenReturn("UTC");
        Mockito.when(attrsAll.getValue("key")).thenReturn("myTimestampKey");

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // --------------------------------------------------------------------
        // Act – invoke the protected method via a public wrapper
        // --------------------------------------------------------------------
        TimestampAction testable = new TimestampAction() {
            public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic, String name, Attributes a) {
                return super.buildCurrentModel(ic, name, a);
            }
        };
        Model modelAll = testable.exposeBuildCurrentModel(ctx, "timestamp", attrsAll);

        // --------------------------------------------------------------------
        // Assert – verify the model is a TimestampModel with the expected values
        // --------------------------------------------------------------------
        assertTrue("Returned model should be a TimestampModel", modelAll instanceof TimestampModel);
        TimestampModel tsModelAll = (TimestampModel) modelAll;
        assertThat(tsModelAll.getPattern(), is("yyyy-MM-dd HH:mm:ss"));
        assertThat(tsModelAll.getTimeZone(), is("UTC"));
        assertThat(tsModelAll.getKey(), is("myTimestampKey"));

        // --------------------------------------------------------------------
        // Arrange – second scenario: key attribute omitted (default key expected)
        // --------------------------------------------------------------------
        Attributes attrsNoKey = Mockito.mock(Attributes.class);
        Mockito.when(attrsNoKey.getValue("pattern")).thenReturn("dd/MM/yyyy");
        Mockito.when(attrsNoKey.getValue("timeZone")).thenReturn("America/New_York");
        Mockito.when(attrsNoKey.getValue("key")).thenReturn(null); // simulate missing attribute

        // --------------------------------------------------------------------
        // Act – invoke again with the second set of attributes
        // --------------------------------------------------------------------
        Model modelNoKey = testable.exposeBuildCurrentModel(ctx, "timestamp", attrsNoKey);

        // --------------------------------------------------------------------
        // Assert – verify default key is used while other properties are set correctly
        // --------------------------------------------------------------------
        assertTrue("Returned model should be a TimestampModel", modelNoKey instanceof TimestampModel);
        TimestampModel tsModelNoKey = (TimestampModel) modelNoKey;
        assertThat(tsModelNoKey.getPattern(), is("dd/MM/yyyy"));
        assertThat(tsModelNoKey.getTimeZone(), is("America/New_York"));
        // The default key defined in TimestampAction is "timestamp"
        assertThat(tsModelNoKey.getKey(), is("timestamp"));
    }
}
