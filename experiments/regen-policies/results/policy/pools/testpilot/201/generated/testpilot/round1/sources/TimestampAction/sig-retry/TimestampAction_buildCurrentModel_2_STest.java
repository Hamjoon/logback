package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link TimestampAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The anonymous subclass was referenced through the base type {@code TimestampAction},
 *       therefore the public wrapper method {@code exposeBuildCurrentModel} was not visible.</li>
 *   <li>The {@code TimestampModel} class in the version under test does not expose public
 *       getters for {@code pattern}, {@code timeZone} and {@code key}.  The test now reads
 *       those fields via reflection, which works regardless of the actual accessor naming.</li>
 * </ul>
 *
 * <p>This version defines a named static subclass that makes the protected method public,
 * and uses reflection to verify the internal state of the created {@code TimestampModel}.
 */
public class TimestampAction_buildCurrentModel_2_STest {

    /** Helper subclass that makes the protected {@code buildCurrentModel} method public. */
    private static class TestableTimestampAction extends TimestampAction {
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ic,
                                             String name,
                                             Attributes a) {
            return super.buildCurrentModel(ic, name, a);
        }
    }

    /** Utility to read a private field value (as {@code String}) from a model instance. */
    private static String getStringField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (String) f.get(obj);
    }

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
        // Act – invoke the protected method via the public wrapper
        // --------------------------------------------------------------------
        TestableTimestampAction testable = new TestableTimestampAction();
        Model modelAll = testable.exposeBuildCurrentModel(ctx, "timestamp", attrsAll);

        // --------------------------------------------------------------------
        // Assert – verify the model is a TimestampModel with the expected values
        // --------------------------------------------------------------------
        assertTrue("Returned model should be a TimestampModel", modelAll instanceof TimestampModel);
        TimestampModel tsModelAll = (TimestampModel) modelAll;

        assertThat(getStringField(tsModelAll, "pattern"), is("yyyy-MM-dd HH:mm:ss"));
        assertThat(getStringField(tsModelAll, "timeZone"), is("UTC"));
        assertThat(getStringField(tsModelAll, "key"), is("myTimestampKey"));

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

        assertThat(getStringField(tsModelNoKey, "pattern"), is("dd/MM/yyyy"));
        assertThat(getStringField(tsModelNoKey, "timeZone"), is("America/New_York"));
        // The default key defined in TimestampAction is "timestamp"
        assertThat(getStringField(tsModelNoKey, "key"), is("timestamp"));
    }
}
