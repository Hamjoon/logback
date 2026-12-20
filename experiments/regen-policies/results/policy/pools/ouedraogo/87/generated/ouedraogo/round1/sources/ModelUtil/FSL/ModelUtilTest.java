package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class ModelUtilTest {

    /**
     * Verify that {@code resetForReuse(null)} does not throw any exception.
     */
    @Test
    public void resetForReuse_nullArgumentDoesNothing() {
        // should simply return – no NPE, no side‑effects
        ModelUtil.resetForReuse(null);
    }

    /**
     * Verify that {@code resetForReuse(Model)} forwards the call to the model
     * without altering the observable state of the model that we can see via
     * its public API.  The test creates a {@link Model}, mutates a visible
     * property, invokes the method and checks that the mutation is still
     * present (i.e. the call did not corrupt the object).
     */
    @Test
    public void resetForReuse_validModelDoesNotCorruptModel() {
        Model model = new Model();               // concrete class, public ctor assumed
        model.setTag("originalTag");
        model.setLineNumber(123);

        // sanity check before the call
        assertEquals("originalTag", model.getTag());
        assertEquals(123, model.getLineNumber());

        // the method under test
        ModelUtil.resetForReuse(model);

        // after the call the visible fields must stay unchanged
        assertEquals("originalTag", model.getTag());
        assertEquals(123, model.getLineNumber());
    }

    /**
     * Verify that {@code setProperty} stores a single key/value pair in the
     * {@link ModelInterpretationContext}.  The MIC is created with a {@code null}
     * {@link Context} because the underlying implementation of
     * {@code PropertyModelHandlerHelper#setProperty} only touches the property
     * map – it does not require a fully‑initialised {@code Context}.
     */
    @Test
    public void setProperty_localScopeAddsProperty() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        String key = "myKey";
        String value = "myValue";

        ModelUtil.setProperty(mic, key, value, ActionUtil.Scope.LOCAL);

        assertEquals("Property should be stored in the MIC", value, mic.getProperty(key));
    }

    /**
     * Verify that {@code setProperty} works with the {@code CONTEXT} scope.
     * The behaviour of the helper is the same for the purpose of this test –
     * the property must become visible through {@code getProperty}.
     */
    @Test
    public void setProperty_contextScopeAddsProperty() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        String key = "ctxKey";
        String value = "ctxValue";

        ModelUtil.setProperty(mic, key, value, ActionUtil.Scope.CONTEXT);

        assertEquals("Property should be stored in the MIC for CONTEXT scope",
                value, mic.getProperty(key));
    }

    /**
     * Verify that {@code setProperties} adds every entry from a {@link Properties}
     * instance to the {@link ModelInterpretationContext}.
     */
    @Test
    public void setProperties_multipleEntriesAreAdded() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Properties props = new Properties();
        props.setProperty("first", "1");
        props.setProperty("second", "2");
        props.setProperty("third", "3");

        ModelUtil.setProperties(mic, props, ActionUtil.Scope.LOCAL);

        assertEquals("1", mic.getProperty("first"));
        assertEquals("2", mic.getProperty("second"));
        assertEquals("3", mic.getProperty("third"));
    }

    /**
     * Ensure that passing a {@code null} {@link ModelInterpretationContext}
     * to {@code setProperty} results in a {@link NullPointerException}.
     * The helper method does not guard against a null container, so the
     * exception is expected and is part of the contract.
     */
    @Test(expected = NullPointerException.class)
    public void setProperty_nullMicThrowsNPE() {
        ModelUtil.setProperty(null, "k", "v", ActionUtil.Scope.LOCAL);
    }

    /**
     * Ensure that passing a {@code null} {@link ModelInterpretationContext}
     * to {@code setProperties} results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void setProperties_nullMicThrowsNPE() {
        Properties props = new Properties();
        props.setProperty("a", "b");
        ModelUtil.setProperties(null, props, ActionUtil.Scope.LOCAL);
    }

    /**
     * Verify that an empty {@link Properties} object does not cause any
     * side‑effects or exceptions.
     */
    @Test
    public void setProperties_emptyPropertiesIsNoOp() {
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Properties empty = new Properties();

        // should complete without exception
        ModelUtil.setProperties(mic, empty, ActionUtil.Scope.LOCAL);

        // the property map must stay empty
        assertTrue("Property map should be empty after adding empty Properties",
                mic.getCopyOfPropertyMap().isEmpty());
    }
}
