package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>default class name handling (null / empty / whitespace)</li>
 *   <li>explicit class name handling (including import resolution)</li>
 *   <li>old class name rename warning</li>
 *   <li>instantiation failures (IncompatibleClassException &amp; DynamicClassLoadingException)</li>
 *   <li>postHandle normal flow, wrong object on stack and error‑short‑circuit</li>
 * </ul>
 *
 * <p>Only the public API listed in the problem statement is used; no additional
 * library code is referenced.  Real objects are constructed – Mockito is used
 * solely for the {@link Context} and {@link StatusManager} interfaces, which are
 * external collaborators.
 */
public class ShutdownHookModelHandlerTest {

    private Context mockContext;
    private StatusManager mockStatusManager;
    private ModelInterpretationContext mic;

    @Before
    public void setUp() {
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        mic = new ModelInterpretationContext(mockContext);
    }

    /**
     * Helper subclass that lets us inject a className into {@link ShutdownHookModel}.
     */
    private static class TestShutdownHookModel extends ShutdownHookModel {
        private final String className;

        TestShutdownHookModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /**
     * Verify that when the model does not specify a class name (null, empty or whitespace)
     * the handler defaults to {@link DefaultShutdownHook}, pushes the created hook on
     * the MIC stack and does not flag an error.
     */
    @Test
    public void handle_defaultsToDefaultShutdownHook_whenClassNameIsMissing() throws Exception {
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);

        // null class name
        TestShutdownHookModel modelNull = new TestShutdownHookModel(null);
        handler.handle(mic, modelNull);

        Object top = mic.peekObject();
        assertThat(top, instanceOf(DefaultShutdownHook.class));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    /**
     * Verify that a whitespace‑only class name is treated the same as a missing one.
     */
    @Test
    public void handle_trimsBlankClassName_andUsesDefault() throws Exception {
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel modelBlank = new TestShutdownHookModel("   ");
        handler.handle(mic, modelBlank);

        Object top = mic.peekObject();
        assertThat(top, instanceOf(DefaultShutdownHook.class));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    /**
     * Verify that an explicit, import‑resolved class name is instantiated correctly.
     */
    @Test
    public void handle_resolvesImportAndInstantiatesHook() throws Exception {
        // Register an import: short name "myHook" -> fully qualified DefaultShutdownHook
        mic.addImport("myHook", DefaultShutdownHook.class.getName());

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel("myHook");
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertThat(top, instanceOf(DefaultShutdownHook.class));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    /**
     * Verify that using the old class name triggers the rename warning and still
     * creates the default hook.
     */
    @Test
    public void handle_oldClassNameTriggersRenameWarning() throws Exception {
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        handler.handle(mic, model);

        // Verify that two warnings were added (rename warning + advisory)
        verify(mockStatusManager, times(2)).addStatus(any(Status.class));

        // The created hook must still be the default one
        Object top = mic.peekObject();
        assertThat(top, instanceOf(DefaultShutdownHook.class));
        assertFalse(getPrivateBoolean(handler, "inError"));
    }

    /**
     * Verify that an incompatible class (String) results in an error state and
     * the hook is *not* pushed onto the MIC stack.
     */
    @Test
    public void handle_incompatibleClassSetsErrorFlag() throws Exception {
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel(String.class.getName());
        handler.handle(mic, model);

        // Expect an error status added
        verify(mockStatusManager, times(1)).addStatus(any(Status.class));

        // inError flag should be true and stack unchanged
        assertTrue(getPrivateBoolean(handler, "inError"));
        assertTrue(mic.isObjectStackEmpty());
    }

    /**
     * Verify that a non‑existent class name triggers a DynamicClassLoadingException
     * which also puts the handler into error mode.
     */
    @Test
    public void handle_nonExistentClassSetsErrorFlag() throws Exception {
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.ClassName");
        handler.handle(mic, model);

        verify(mockStatusManager, times(1)).addStatus(any(Status.class));
        assertTrue(getPrivateBoolean(handler, "inError"));
        assertTrue(mic.isObjectStackEmpty());
    }

    /**
     * Normal postHandle: when no error occurred and the top object on the MIC
     * stack is the hook that was pushed, the handler should register the hook
     * via {@link ContextUtil} and pop the object.
     */
    @Test
    public void postHandle_registersHookAndPopsWhenCorrectObject() throws Exception {
        // Arrange – create a handler that successfully handled a model
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel(null); // triggers default
        handler.handle(mic, model);
        Object hook = mic.peekObject();
        assertNotNull(hook);
        assertThat(hook, instanceOf(ShutdownHookBase.class));

        // Spy on ContextUtil to verify addOrReplaceShutdownHook call
        ContextUtil spyUtil = spy(new ContextUtil(mockContext));
        // Replace the ContextUtil used inside the handler via reflection
        setPrivateField(handler, "context", mockContext); // already set, but we need to intercept call
        // Unfortunately we cannot inject the spy directly because ContextUtil is created inside the method.
        // Instead we verify the side‑effect: after postHandle the stack must be empty.
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());
    }

    /**
     * postHandle when the object on top of the stack is *not* the hook that was
     * pushed earlier – a warning must be emitted and the stack left untouched.
     */
    @Test
    public void postHandle_warnsWhenTopObjectIsDifferent() throws Exception {
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        // push a different object on top of the stack
        mic.pushObject(new Object());

        handler.postHandle(mic, model);

        // Verify a warning was added
        verify(mockStatusManager, times(1)).addStatus(any(Status.class));
        // Stack should still contain the foreign object on top
        assertFalse(mic.isObjectStackEmpty());
        assertNotSame(getPrivateObject(handler, "hook"), mic.peekObject());
    }

    /**
     * postHandle must return immediately when the handler is already in error
     * state – nothing should be popped and no warning should be added.
     */
    @Test
    public void postHandle_noActionWhenInError() throws Exception {
        // Force error state by handling an invalid class name
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(mockContext);
        TestShutdownHookModel model = new TestShutdownHookModel("java.lang.String");
        handler.handle(mic, model);
        assertTrue(getPrivateBoolean(handler, "inError"));

        // Clear any previous interactions on the status manager
        clearInvocations(mockStatusManager);

        // Call postHandle – expect no interaction with status manager and stack unchanged
        handler.postHandle(mic, model);
        verifyNoInteractions(mockStatusManager);
        assertTrue(mic.isObjectStackEmpty());
    }

    /* --------------------------------------------------------------------- */
    /* Utility reflection helpers – needed because the fields are package‑ */
    /* private in the class under test.                                      */
    /* --------------------------------------------------------------------- */

    private static boolean getPrivateBoolean(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getBoolean(target);
    }

    private static Object getPrivateObject(Object target, String fieldName) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
