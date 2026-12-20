package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /**
     * Helper method to create a {@link ModelInterpretationContext} with a {@code null}
     * {@link Context}. The real Logback implementation tolerates a {@code null}
     * context for the operations we exercise (substitution, stack handling and
     * dependency registration). This keeps the test free from any library‑internal
     * concrete {@code Context} implementations that are not part of the public API
     * supplied in the task description.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext((Context) null);
    }

    /**
     * Verify that the analyser reports the correct supported model class.
     */
    @Test
    public void testGetSupportedModelClass() {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(null);
        assertEquals(AppenderRefModel.class, analyser.getSupportedModelClass());
    }

    /**
     * When the model stack is empty the dependant should be the {@link AppenderRefModel}
     * itself. The analyser must substitute the reference value before creating the
     * {@link DependencyDefinition}.
     */
    @Test
    public void testHandle_WithEmptyStack_UsesAppenderRefAsDepender() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        // define a substitution property and reference it from the model
        mic.addSubstitutionProperty("myRef", "APPENDER_A");

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${myRef}");

        // pre‑condition checks
        assertTrue(mic.isModelStackEmpty());

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(null);
        analyser.handle(mic, appenderRef);

        // After handling we expect one dependency definition registered.
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        // The dependant (the model that declares the dependency) must be the appenderRef itself.
        List<String> dependeeNames = mic.getDependeeNamesForModel(appenderRef);
        assertEquals(1, dependeeNames.size());
        assertEquals("APPENDER_A", dependeeNames.get(0));

        // The global lookup for the dependee name must also be true.
        assertTrue(mic.hasDependers("APPENDER_A"));
    }

    /**
     * When the model stack is **not** empty the dependant should be the model that
     * sits on the top of the stack (the parent model). The analyser must still
     * perform substitution on the reference string.
     */
    @Test
    public void testHandle_WithNonEmptyStack_UsesParentModelAsDepender() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        // substitution set‑up
        mic.addSubstitutionProperty("parentRef", "APPENDER_B");

        // parent model – a plain {@link Model} instance
        Model parent = new Model();
        mic.pushModel(parent); // now the stack is non‑empty

        // appender‑ref model that refers to a property
        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("${parentRef}");

        // sanity check
        assertFalse(mic.isModelStackEmpty());

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(null);
        analyser.handle(mic, appenderRef);

        // One dependency must be registered.
        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        // The dependant should be the *parent* model, not the appender‑ref model.
        List<String> parentDependees = mic.getDependeeNamesForModel(parent);
        assertEquals(1, parentDependees.size());
        assertEquals("APPENDER_B", parentDependees.get(0));

        // The appender‑ref model must not have any dependee entries.
        List<String> refDependees = mic.getDependeeNamesForModel(appenderRef);
        assertTrue(refDependees.isEmpty());

        // Global lookup must recognise the dependee name.
        assertTrue(mic.hasDependers("APPENDER_B"));
    }

    /**
     * The analyser must gracefully handle a {@code null} reference value. In this
     * situation the substitution result is {@code null} and the dependency should
     * still be recorded (the API does not forbid it). The test asserts that no
     * exception is thrown and that a dependency entry with a {@code null} name is
     * stored.
     */
    @Test
    public void testHandle_NullReference() throws ModelHandlerException {
        ModelInterpretationContext mic = createMic();

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef(null); // explicit null

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(null);
        analyser.handle(mic, appenderRef);

        List<DependencyDefinition> deps = mic.getDependencyDefinitions();
        assertEquals(1, deps.size());

        // The dependant is the appender‑ref model itself because the stack is empty.
        List<String> depNames = mic.getDependeeNamesForModel(appenderRef);
        // The library treats a null name as “no name”; the list should be empty.
        assertTrue(depNames.isEmpty());

        // hasDependers(null) should safely return false rather than throwing.
        assertFalse(mic.hasDependers(null));
    }

    /**
     * The {@code toString()} implementation inherited from {@link ModelHandlerBase}
     * should contain the simple class name, which helps with debugging.
     */
    @Test
    public void testToStringContainsClassName() {
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(null);
        String s = analyser.toString();
        assertNotNull(s);
        assertTrue(s.contains(AppenderRefDependencyAnalyser.class.getSimpleName()));
    }
}
