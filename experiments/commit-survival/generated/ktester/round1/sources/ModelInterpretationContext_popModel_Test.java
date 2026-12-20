package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.EmptyStackException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_popModel_Test {

    @Mock
    Context // mocked Context required by the constructor
    mockContext;

    // instance under test
    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test case
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        mic = null;
    }

    @Test
    void popModel_returnsTheModelThatWasPushed() {
        // given
        Model expectedModel = mock(Model.class);
        mic.pushModel(expectedModel);
        // when
        Model actualModel = mic.popModel();
        // then
        assertSame(expectedModel, actualModel, "popModel should return the model that was pushed");
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after popping the only element");
    }

    @Test
    void popModel_throwsEmptyStackExceptionWhenStackIsEmpty() {
        // given: an empty model stack (default state)
        // when / then
        assertThrows(EmptyStackException.class, () -> mic.popModel(), "popModel should throw EmptyStackException when the model stack is empty");
    }

    /**
     * Verify LIFO order when multiple models are pushed.
     * <p>
     * Steps:
     * <ol>
     *   <li>Push Model A, then Model B.</li>
     *   <li>First pop returns Model B.</li>
     *   <li>Second pop returns Model A.</li>
     *   <li>After the second pop the stack is empty.</li>
     * </ol>
     */
    @Test
    void popModel_multiplePushes_returnsInLIFOOrder() {
        // given
        Model modelA = mock(Model.class);
        Model modelB = mock(Model.class);
        // first pushed
        mic.pushModel(modelA);
        // second pushed (top of stack)
        mic.pushModel(modelB);
        // when - first pop
        Model firstPop = mic.popModel();
        // then
        assertSame(modelB, firstPop, "First pop should return the last model pushed (Model B)");
        assertFalse(mic.isModelStackEmpty(), "Model stack should not be empty after one pop when two were pushed");
        // when - second pop
        Model secondPop = mic.popModel();
        // then
        assertSame(modelA, secondPop, "Second pop should return the first model pushed (Model A)");
        assertTrue(mic.isModelStackEmpty(), "Model stack should be empty after popping all pushed models");
    }
}
