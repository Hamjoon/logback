package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThenModelHandler_makeInstance_1_STest {

    /**
     * Helper that creates a {@link ModelInterpretationContext} instance and injects the
     * required {@link Model} and {@link IfModel} via reflection.  The Logback classes do not
     * expose public setters for these fields, so reflection is the most reliable way to
     * prepare the test fixture without depending on internal implementation details.
     */
    private ModelInterpretationContext createContext(Context ctx, Model model, IfModel ifModel) {
        try {
            // Try the constructor that accepts a Context; fall back to a no‑arg constructor.
            ModelInterpretationContext mic;
            try {
                Constructor<ModelInterpretationContext> ctor = ModelInterpretationContext.class
                        .getDeclaredConstructor(Context.class);
                ctor.setAccessible(true);
                mic = ctor.newInstance(ctx);
            } catch (NoSuchMethodException e) {
                Constructor<ModelInterpretationContext> ctor = ModelInterpretationContext.class
                        .getDeclaredConstructor();
                ctor.setAccessible(true);
                mic = ctor.newInstance();
            }

            // Inject the current model (ThenModel) and the surrounding IfModel.
            Field modelField = ModelInterpretationContext.class.getDeclaredField("model");
            modelField.setAccessible(true);
            modelField.set(mic, model);

            Field ifModelField = ModelInterpretationContext.class.getDeclaredField("ifModel");
            ifModelField.setAccessible(true);
            ifModelField.set(mic, ifModel);

            return mic;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to create ModelInterpretationContext for test", ex);
        }
    }

    /**
     * Helper that sets the branch state of an {@link IfModel} via reflection.
     * The actual enum constants differ between Logback versions, so we obtain them
     * dynamically rather than referring to a specific constant name.
     */
    private void setBranchState(IfModel ifModel, boolean trueBranch) {
        try {
            // Obtain the nested enum type.
            Class<?> branchStateClass = Class.forName(
                    "ch.qos.logback.core.model.conditional.IfModel$BranchState");

            // Retrieve the enum constants (order is deterministic for a given version).
            Object[] constants = branchStateClass.getEnumConstants();
            if (constants == null || constants.length < 2) {
                throw new IllegalStateException("BranchState enum does not contain enough constants");
            }

            // Choose the first constant for TRUE and the second for FALSE.
            Object state = trueBranch ? constants[0] : constants[1];

            // Set the private field inside IfModel.
            Field branchStateField = IfModel.class.getDeclaredField("branchState");
            branchStateField.setAccessible(true);
            branchStateField.set(ifModel, state);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to set branch state on IfModel", ex);
        }
    }

    @Test
    public void testMakeInstance() {
        // ------------------------------------------------------------
        // Arrange – create the objects that the static factory needs.
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // a real ThenModel instance (the model that the handler will process)
        ThenModel thenModel = new ThenModel();

        // an IfModel whose branch state we can toggle
        IfModel ifModel = new IfModel();

        // ------------------------------------------------------------
        // TRUE branch – expect a concrete ThenModelHandler.
        // ------------------------------------------------------------
        setBranchState(ifModel, true); // set to TRUE

        ModelInterpretationContext icTrue = createContext(mockContext, thenModel, ifModel);
        ModelHandlerBase handlerTrue = ThenModelHandler.makeInstance(mockContext, icTrue);

        assertNotNull("Handler should not be null when branch is TRUE", handlerTrue);
        assertTrue("Handler should be an instance of ThenModelHandler when branch is TRUE",
                handlerTrue instanceof ThenModelHandler);

        // ------------------------------------------------------------
        // FALSE branch – expect a generic ModelHandlerBase (not ThenModelHandler).
        // ------------------------------------------------------------
        setBranchState(ifModel, false); // set to FALSE

        ModelInterpretationContext icFalse = createContext(mockContext, thenModel, ifModel);
        ModelHandlerBase handlerFalse = ThenModelHandler.makeInstance(mockContext, icFalse);

        assertNotNull("Handler should not be null when branch is FALSE", handlerFalse);
        assertFalse("Handler must NOT be an instance of ThenModelHandler when branch is FALSE",
                handlerFalse instanceof ThenModelHandler);
    }
}
