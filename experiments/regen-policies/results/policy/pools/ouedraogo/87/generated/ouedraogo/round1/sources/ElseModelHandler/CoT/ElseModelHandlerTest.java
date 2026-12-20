package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    // ----------------------------------------------------------------------
    // 1. List of public methods (including inherited) that we will test
    // ----------------------------------------------------------------------
    //   public ElseModelHandler(Context context)
    //   public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    //   protected Class<ElseModel> getSupportedModelClass()
    //   public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    // ----------------------------------------------------------------------

    /**
     * Helper to create a ModelInterpretationContext with a *null* Context.
     * The real Context is not needed for the behaviour we test.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(null);
    }

    // ----------------------------------------------------------------------
    // Basic test cases
    // ----------------------------------------------------------------------

    @Test
    public void testMakeInstance_returnsElseModelHandler() {
        ModelHandlerBase handler = ElseModelHandler.makeInstance(null, createMic());
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }

    @Test
    public void testGetSupportedModelClass_returnsElseModelClass() {
        ElseModelHandler handler = new ElseModelHandler(null);
        Class<ElseModel> cls = handler.getSupportedModelClass();
        assertEquals(ElseModel.class, cls);
    }

    // ----------------------------------------------------------------------
    // Edge‑case / branch tests for handle(...)
    // ----------------------------------------------------------------------

    @Test
    public void testHandle_parentNotIfModel_marksElseAsSkipped() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        Model unexpectedParent = new Model();               // not an IfModel
        mic.pushModel(unexpectedParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert – the ElseModel must be marked as skipped
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel",
                elseModel.isSkipped());
    }

    @Test
    public void testHandle_ifModelNonElseBranch_deepMarksSkipped() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH); // any state except ELSE_BRANCH
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert – deepMarkAsSkipped should have set the skipped flag
        assertTrue("ElseModel should be deep‑marked as skipped when IfModel is not in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    @Test
    public void testHandle_ifModelElseBranch_doesNotSkip() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act
        handler.handle(mic, elseModel);

        // Assert – the ElseModel must stay un‑skipped
        assertFalse("ElseModel should NOT be marked as skipped when parent IfModel is in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    @Test(expected = ClassCastException.class)
    public void testHandle_wrongModelType_throwsClassCastException() throws Exception {
        // Arrange
        ModelInterpretationContext mic = createMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        Model notElseModel = new Model(); // not an ElseModel

        ElseModelHandler handler = new ElseModelHandler(null);

        // Act – should throw ClassCastException because of the cast inside handle()
        handler.handle(mic, notElseModel);
    }

    // ----------------------------------------------------------------------
    // Additional edge cases
    // ----------------------------------------------------------------------

    @Test
    public void testHandle_nullMic_throwsNullPointerException() throws Exception {
        ElseModelHandler handler = new ElseModelHandler(null);
        ElseModel elseModel = new ElseModel();

        try {
            handler.handle(null, elseModel);
            fail("Expected NullPointerException when mic is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testMakeInstance_withNullContext_andNullMic_returnsHandler() {
        ModelHandlerBase handler = ElseModelHandler.makeInstance(null, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }
}
