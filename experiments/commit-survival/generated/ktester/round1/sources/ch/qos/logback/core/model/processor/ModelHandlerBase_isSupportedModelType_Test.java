package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_isSupportedModelType_Test {

    /**
     * Mocked {@link Context} – required by the {@code ModelHandlerBase} constructor.
     */
    @Mock
    Context mockContext;

    /**
     * The concrete handler used in the tests.
     */
    TestModelHandler handler;

    /**
     * The class that the handler claims to support.
     */
    static final Class<? extends Model> SUPPORTED_CLASS = SupportedModel.class;

    /**
     * Minimal concrete implementation of {@link ModelHandlerBase} for testing.
     */
    private static class TestModelHandler extends ModelHandlerBase {

        private final Class<? extends Model> supportedClass;

        TestModelHandler(Context context, Class<? extends Model> supportedClass) {
            super(context);
            this.supportedClass = supportedClass;
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return supportedClass;
        }

        @Override
        public void handle(ModelInterpretationContext intercon, Model model) {
            // No‑op – not needed for these tests.
        }

        @Override
        public void postHandle(ModelInterpretationContext intercon, Model model) {
            // No‑op – not needed for these tests.
        }

        @Override
        public String toString() {
            return "TestModelHandler";
        }
    }

    /**
     * Simple concrete {@link Model} that is considered "supported".
     * <p>
     * NOTE: The class must be {@code public} so that a dynamically compiled subclass
     * generated in {@link #whenModelFromDifferentClassLoaderIsAssignable_thenReturnsTrueAndNoError()}
     * can extend it from a different {@link ClassLoader}.
     * </p>
     */
    public static class SupportedModel extends Model {
        // No additional behaviour required for the test.
    }

    /**
     * Simple concrete {@link Model} that is *not* supported by the handler.
     */
    public static class UnsupportedModel extends Model {
        // No additional behaviour required for the test.
    }

    /**
     * Subclass of the supported model – used to verify polymorphic acceptance.
     */
    private static class SupportedModelSubclass extends SupportedModel {
        // No additional behaviour required for the test.
    }

    /**
     * Simple {@link javax.tools.JavaFileObject} that holds source or byte‑code in memory.
     */
    private static class InMemoryJavaFileObject extends javax.tools.SimpleJavaFileObject {

        private final String source;

        private java.io.ByteArrayOutputStream byteCode;

        InMemoryJavaFileObject(String className, String source) {
            super(java.net.URI.create("string:///" + className.replace('.', '/') + javax.tools.JavaFileObject.Kind.SOURCE.extension), javax.tools.JavaFileObject.Kind.SOURCE);
            this.source = source;
        }

        InMemoryJavaFileObject(String className, javax.tools.JavaFileObject.Kind kind) {
            super(java.net.URI.create("mem:///" + className.replace('.', '/') + kind.extension), kind);
            this.source = null;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            if (source == null) {
                throw new IllegalStateException("No source code");
            }
            return source;
        }

        @Override
        public java.io.OutputStream openOutputStream() {
            byteCode = new java.io.ByteArrayOutputStream();
            return byteCode;
        }

        byte[] getByteCode() {
            return byteCode.toByteArray();
        }
    }

    /**
     * ClassLoader that loads a single class from a supplied byte array.
     */
    private static class InMemoryClassLoader extends ClassLoader {

        private final byte[] byteCode;

        InMemoryClassLoader(ClassLoader parent, byte[] byteCode) {
            super(parent);
            this.byteCode = byteCode;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (byteCode != null && name.endsWith("DynamicSupportedSubclass")) {
                return defineClass(name, byteCode, 0, byteCode.length);
            }
            return super.findClass(name);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test and spy it so that we can verify addError().
        handler = spy(new TestModelHandler(mockContext, SUPPORTED_CLASS));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions on the spy to keep tests independent.
        clearInvocations(handler);
    }

    /**
     * Verifies that a supported model type yields {@code true} and does **not** log an error.
     */
    @Test
    void whenModelIsSupported_thenReturnsTrueAndNoError() {
        Model supportedModel = new SupportedModel();
        boolean result = handler.isSupportedModelType(supportedModel);
        assertTrue(result, "Handler should accept a model of the supported type");
        verify(handler, never()).addError(anyString());
    }

    /**
     * Verifies that an unsupported model type yields {@code false} and logs an appropriate error.
     */
    @Test
    void whenModelIsNotSupported_thenReturnsFalseAndLogsError() {
        Model unsupportedModel = new UnsupportedModel();
        boolean result = handler.isSupportedModelType(unsupportedModel);
        assertFalse(result, "Handler should reject a model of an unsupported type");
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(handler, times(1)).addError(captor.capture());
        String loggedMessage = captor.getValue();
        assertNotNull(loggedMessage, "Error message should not be null");
        assertTrue(loggedMessage.contains(SUPPORTED_CLASS.getName()), "Error message should contain the supported class name");
    }

    /**
     * {@code null} model should be treated as unsupported and cause an error log.
     */
    @Test
    void whenModelIsNull_thenReturnsFalseAndLogsError() {
        boolean result = handler.isSupportedModelType(null);
        assertFalse(result, "Null model must be rejected");
        verify(handler, times(1)).addError(anyString());
    }

    /**
     * A subclass of the supported model type must also be accepted.
     */
    @Test
    void whenModelIsSubclassOfSupported_thenReturnsTrueAndNoError() {
        Model subclassModel = new SupportedModelSubclass();
        boolean result = handler.isSupportedModelType(subclassModel);
        assertTrue(result, "Subclass of supported model should be accepted");
        verify(handler, never()).addError(anyString());
    }

    /**
     * Simulate a model loaded by a different class‑loader but still assignable to the supported type.
     */
    @Test
    void whenModelFromDifferentClassLoaderIsAssignable_thenReturnsTrueAndNoError() throws Exception {
        ClassLoader parent = ModelHandlerBase_isSupportedModelType_Test.class.getClassLoader();
        Class<? extends Model> dynamicSubclass = loadSubclassWithSeparateLoader(parent, SupportedModel.class);
        Model modelFromOtherLoader = dynamicSubclass.getDeclaredConstructor().newInstance();
        boolean result = handler.isSupportedModelType(modelFromOtherLoader);
        assertTrue(result, "Model from different class‑loader that is assignable should be accepted");
        verify(handler, never()).addError(anyString());
    }

    /**
     * If {@code getSupportedModelClass()} returns {@code null}, a {@link NullPointerException} is expected.
     */
    @Test
    void whenSupportedModelClassIsNull_thenThrowsNullPointerException() {
        TestModelHandler nullClassHandler = spy(new TestModelHandler(mockContext, null) {

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                return null;
            }
        });
        Model anyModel = new SupportedModel();
        assertThrows(NullPointerException.class, () -> nullClassHandler.isSupportedModelType(anyModel), "A null supported class should cause NPE");
        verify(nullClassHandler, never()).addError(anyString());
    }

    /**
     * If {@code getSupportedModelClass()} throws a runtime exception, it must propagate unchanged.
     */
    @Test
    void whenSupportedModelClassMethodThrowsException_thenExceptionPropagates() {
        RuntimeException expected = new IllegalStateException("boom");
        TestModelHandler explodingHandler = spy(new TestModelHandler(mockContext, SUPPORTED_CLASS) {

            @Override
            protected Class<? extends Model> getSupportedModelClass() {
                throw expected;
            }
        });
        Model anyModel = new SupportedModel();
        RuntimeException actual = assertThrows(RuntimeException.class, () -> explodingHandler.isSupportedModelType(anyModel), "Exception from getSupportedModelClass() should propagate");
        assertSame(expected, actual, "Propagated exception must be the original one");
        verify(explodingHandler, never()).addError(anyString());
    }

    /**
     * Loads a subclass of {@code superClass} using a brand‑new {@link ClassLoader}
     * that only delegates loading of {@code Model} and its super‑classes.
     *
     * <p>This mimics the situation where the subclass originates from a different
     * class‑loader but still extends the supported type.</p>
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends Model> loadSubclassWithSeparateLoader(ClassLoader parent, Class<? extends Model> superClass) throws Exception {
        String pkg = ModelHandlerBase_isSupportedModelType_Test.class.getPackageName();
        String subclassName = pkg + ".DynamicSupportedSubclass";
        String source = """
            package %s;
            public class DynamicSupportedSubclass extends %s {
                public DynamicSupportedSubclass() { super(); }
            }
            """.formatted(pkg, superClass.getCanonicalName());
        javax.tools.JavaCompiler compiler = javax.tools.ToolProvider.getSystemJavaCompiler();
        javax.tools.JavaFileObject file = new InMemoryJavaFileObject(subclassName, source);
        javax.tools.StandardJavaFileManager stdFileManager = compiler.getStandardFileManager(null, null, null);
        final InMemoryJavaFileObject[] compiledClassHolder = new InMemoryJavaFileObject[1];
        javax.tools.JavaFileManager fileManager = new javax.tools.ForwardingJavaFileManager<>(stdFileManager) {

            @Override
            public javax.tools.JavaFileObject getJavaFileForOutput(javax.tools.JavaFileManager.Location location, String className, javax.tools.JavaFileObject.Kind kind, javax.tools.FileObject sibling) throws IOException {
                InMemoryJavaFileObject obj = new InMemoryJavaFileObject(className, kind);
                compiledClassHolder[0] = obj;
                return obj;
            }
        };
        javax.tools.JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, null, null, null, java.util.Collections.singletonList(file));
        if (!task.call()) {
            throw new IllegalStateException("Compilation of dynamic subclass failed");
        }
        InMemoryJavaFileObject compiledClass = compiledClassHolder[0];
        if (compiledClass == null) {
            throw new IllegalStateException("Compiled class file not captured");
        }
        InMemoryClassLoader loader = new InMemoryClassLoader(parent, compiledClass.getByteCode());
        return (Class<? extends Model>) loader.loadClass(subclassName);
    }
}
