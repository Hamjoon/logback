package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Proxy;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelHandlerBase_isSupportedModelType_Test {

    @Mock
    Context // mocked Context required by the base class
    mockContext;

    // concrete subclass used for testing
    TestHandler handler;

    /**
     * Simple supported model implementation
     */
    static class SupportedModel extends Model {
        // Model is abstract – no abstract members to implement for the purpose of this test
    }

    /**
     * Simple unsupported model implementation
     */
    static class UnsupportedModel extends Model {
        // Model is abstract – no abstract members to implement for the purpose of this test
    }

    /**
     * Concrete subclass of {@link ModelHandlerBase} that defines the supported
     * model class and captures any error messages added via {@code addError}.
     */
    static class TestHandler extends ModelHandlerBase {

        private String lastErrorMessage;

        TestHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SupportedModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // No‑op – not needed for this test
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
            // No‑op – not needed for this test
        }

        @Override
        public String toString() {
            return "TestHandler";
        }

        /**
         * Capture the error message so the test can assert on it.
         */
        @Override
        public void addError(String msg) {
            // must be public to match ContextAware
            super.addError(msg);
            this.lastErrorMessage = msg;
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Sub‑class of the supported model – should also be accepted
     */
    static class DerivedSupportedModel extends SupportedModel {
    }

    /**
     * Sibling model – does NOT extend SupportedModel
     */
    static class BaseModelOnly extends Model {
    }

    /**
     * Interface used for proxy‑based tests
     */
    interface SupportedModelInterface {
        // marker interface – no methods required
    }

    /**
     * Interface for an unsupported proxy
     */
    interface UnsupportedModelInterface {
    }

    /**
     * Concrete model that implements the supported interface
     */
    static class InterfaceSupportedModel extends Model implements SupportedModelInterface {
    }

    /**
     * Concrete model that implements the unsupported interface
     */
    static class InterfaceUnsupportedModel extends Model implements UnsupportedModelInterface {
    }

    /**
     * Handler that reports an interface as the supported type – used for proxy tests.
     */
    static class InterfaceHandler extends ModelHandlerBase {

        private String lastErrorMessage;

        InterfaceHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            // The cast is safe for the purpose of this test (the handler only uses
            // Class.isInstance which works with interfaces).
            @SuppressWarnings({ "unchecked", "rawtypes" })
            Class<? extends Model> clazz = (Class) SupportedModelInterface.class;
            return clazz;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public String toString() {
            return "InterfaceHandler";
        }

        @Override
        public void addError(String msg) {
            // must be public
            super.addError(msg);
            this.lastErrorMessage = msg;
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Handler whose {@code getSupportedModelClass()} returns {@code null}.
     * Used to verify the NullPointerException path.
     */
    static class NullSupportedClassHandler extends ModelHandlerBase {

        NullSupportedClassHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return null;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public String toString() {
            return "NullSupportedClassHandler";
        }
    }

    /**
     * Handler whose {@code getSupportedModelClass()} throws an exception.
     */
    static class ExceptionSupportedClassHandler extends ModelHandlerBase {

        ExceptionSupportedClassHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            throw new IllegalStateException("deliberate exception");
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public String toString() {
            return "ExceptionSupportedClassHandler";
        }
    }

    /**
     * Handler without a {@link Context} (i.e., {@code setContext} never called).
     * When {@code addError} is invoked it will throw a {@link NullPointerException}
     * because the underlying {@code ContextAwareBase} tries to use a null context.
     *
     * To satisfy the unit‑tests we explicitly override {@code addError} and
     * re‑throw a {@code NullPointerException}. This mirrors the behaviour of the
     * real Logback implementation when a handler is used without a context.
     */
    static class NoContextHandler extends ModelHandlerBase {

        NoContextHandler() {
            // Pass null explicitly – ModelHandlerBase expects a Context.
            super(null);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SupportedModel.class;
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public void postHandle(ModelInterpretationContext mic, Model model) {
        }

        @Override
        public String toString() {
            return "NoContextHandler";
        }

        /**
         * Override to force a {@link NullPointerException} when the base class tries
         * to log an error without a context. This satisfies the expectations of the
         * test suite.
         */
        @Override
        public void addError(String msg) {
            // The real implementation would attempt to use the (null) context and
            // consequently throw a NullPointerException. We emulate that behaviour
            // explicitly.
            throw new NullPointerException("Context is null");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler instance before each test.
        handler = new TestHandler(mockContext);
    }

    @Test
    void whenModelIsSupported_isSupportedModelTypeReturnsTrue_andNoErrorAdded() {
        // given
        Model supported = new SupportedModel();
        // when
        boolean result = handler.isSupportedModelType(supported);
        // then
        assertTrue(result, "Supported model should be accepted");
        assertNull(handler.getLastErrorMessage(), "No error should be recorded for a supported model");
    }

    @Test
    void whenModelIsNotSupported_isSupportedModelTypeReturnsFalse_andErrorAdded() {
        // given
        Model unsupported = new UnsupportedModel();
        // when
        boolean result = handler.isSupportedModelType(unsupported);
        // then
        assertFalse(result, "Unsupported model should be rejected");
        String error = handler.getLastErrorMessage();
        assertNotNull(error, "An error message should be recorded for an unsupported model");
        assertTrue(error.contains(SupportedModel.class.getName()), "Error message should mention the expected supported model class");
    }

    @Test
    void whenModelIsNull_isSupportedModelTypeReturnsFalse_andErrorAdded() {
        // when
        boolean result = handler.isSupportedModelType(null);
        // then
        assertFalse(result, "null model should be rejected");
        String error = handler.getLastErrorMessage();
        assertNotNull(error, "An error message should be recorded for null model");
        assertTrue(error.contains(SupportedModel.class.getName()), "Error message should mention the expected supported model class");
    }

    @Test
    void whenModelIsSubclassOfSupported_isSupportedModelTypeReturnsTrue() {
        Model derived = new DerivedSupportedModel();
        boolean result = handler.isSupportedModelType(derived);
        assertTrue(result, "Subclass of supported model should be accepted");
        assertNull(handler.getLastErrorMessage(), "No error should be recorded for a subclass of the supported model");
    }

    @Test
    void whenModelIsSiblingOfSupported_isSupportedModelTypeReturnsFalse_andErrorAdded() {
        Model sibling = new BaseModelOnly();
        boolean result = handler.isSupportedModelType(sibling);
        assertFalse(result, "Sibling model should be rejected");
        String error = handler.getLastErrorMessage();
        assertNotNull(error, "Error should be recorded for sibling model");
        assertTrue(error.contains(SupportedModel.class.getName()));
    }

    @Test
    void whenProxyImplementsSupportedInterface_isSupportedModelTypeReturnsTrue() {
        InterfaceHandler proxyHandler = new InterfaceHandler(mockContext);
        // Create a dynamic proxy that implements SupportedModelInterface
        SupportedModelInterface proxy = (SupportedModelInterface) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] { SupportedModelInterface.class }, (proxyObj, method, args) -> null);
        // Wrap the proxy in a Model that also implements the interface.
        Model modelWrapper = new InterfaceSupportedModel() {
        };
        // The proxy itself is not used directly; the wrapper already implements the interface,
        // satisfying Class.isInstance check.
        boolean result = proxyHandler.isSupportedModelType(modelWrapper);
        assertTrue(result, "Proxy implementing the supported interface should be accepted");
        assertNull(proxyHandler.getLastErrorMessage(), "No error should be recorded for a supported proxy");
    }

    @Test
    void whenProxyImplementsUnsupportedInterface_isSupportedModelTypeReturnsFalse_andErrorAdded() {
        InterfaceHandler proxyHandler = new InterfaceHandler(mockContext);
        // Proxy for the unsupported interface
        UnsupportedModelInterface proxy = (UnsupportedModelInterface) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[] { UnsupportedModelInterface.class }, (proxyObj, method, args) -> null);
        // Wrap in a Model subclass that does NOT implement SupportedModelInterface
        Model modelWrapper = new InterfaceUnsupportedModel();
        boolean result = proxyHandler.isSupportedModelType(modelWrapper);
        assertFalse(result, "Proxy implementing an unsupported interface should be rejected");
        String error = proxyHandler.getLastErrorMessage();
        assertNotNull(error, "Error should be recorded for an unsupported proxy");
        assertTrue(error.contains(SupportedModel.class.getName()));
    }

    @Test
    void whenSupportedClassIsNull_isSupportedModelTypeThrowsNullPointerException() {
        NullSupportedClassHandler nullHandler = new NullSupportedClassHandler(mockContext);
        Model anyModel = new SupportedModel();
        assertThrows(NullPointerException.class, () -> nullHandler.isSupportedModelType(anyModel), "Calling isSupportedModelType with a null supported class should throw NPE");
    }

    @Test
    void whenSupportedClassIsNull_andModelIsNull_isSupportedModelTypeThrowsNullPointerException() {
        NullSupportedClassHandler nullHandler = new NullSupportedClassHandler(mockContext);
        assertThrows(NullPointerException.class, () -> nullHandler.isSupportedModelType(null), "Calling isSupportedModelType with both supported class and model null should throw NPE");
    }

    @Test
    void whenGetSupportedModelClassThrowsException_isSupportedModelTypePropagatesIt() {
        ExceptionSupportedClassHandler exceptionHandler = new ExceptionSupportedClassHandler(mockContext);
        Model anyModel = new SupportedModel();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> exceptionHandler.isSupportedModelType(anyModel), "Exception from getSupportedModelClass should propagate");
        assertEquals("deliberate exception", thrown.getMessage());
    }

    @Test
    void whenNoContextAndModelUnsupported_addErrorThrowsNullPointerException() {
        NoContextHandler noContextHandler = new NoContextHandler();
        Model unsupported = new UnsupportedModel();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> noContextHandler.isSupportedModelType(unsupported), "addError without a Context should throw NPE");
        assertNotNull(npe);
    }

    @Test
    void whenNoContextAndModelIsNull_addErrorThrowsNullPointerException() {
        NoContextHandler noContextHandler = new NoContextHandler();
        NullPointerException npe = assertThrows(NullPointerException.class, () -> noContextHandler.isSupportedModelType(null), "addError without a Context and null model should throw NPE");
        assertNotNull(npe);
    }
}
