package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.CompositeConverter;

class Compiler_createCompositeConverter_Test {

    private Map<String, String> converterMap;

    private ContextBase context;

    private Compiler<Object> compiler;

    /**
     * Simple composite converter used for the successful‑instantiation test.
     */
    public static class DummyCompositeConverter<E> extends CompositeConverter<E> {

        @Override
        protected String transform(E event, String in) {
            // No transformation – just return the input unchanged.
            return in;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converterMap = new HashMap<>();
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the status manager is cleared for the next test.
        StatusManager sm = context.getStatusManager();
        if (sm instanceof ch.qos.logback.core.status.StatusManager) {
            // The concrete implementation provides a reset method.
            ((ch.qos.logback.core.status.StatusManager) sm).clear();
        }
    }

    /**
     * When the keyword is present in {@code converterMap} and the class can be
     * instantiated, the method must return a non‑null {@link CompositeConverter}
     * of the expected type and must not log any error.
     */
    @Test
    void testCreateCompositeConverterSuccess() {
        // Arrange
        String keyword = "dummy";
        converterMap.put(keyword, DummyCompositeConverter.class.getName());
        compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        CompositeNode cn = new CompositeNode(keyword);
        // Act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // Assert
        assertNotNull(result, "CompositeConverter should be created");
        assertTrue(result instanceof DummyCompositeConverter, "Returned converter should be an instance of DummyCompositeConverter");
        // No error status should have been added
        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertTrue(errors.isEmpty(), "No error status expected");
    }

    /**
     * When the keyword is not present in {@code converterMap}, the method must
     * return {@code null} and log an {@link ErrorStatus} explaining the problem.
     */
    @Test
    void testCreateCompositeConverterKeywordNotRegistered() {
        // Arrange
        String unknownKeyword = "unknown";
        // No entry for "unknown" is put into the map
        compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        CompositeNode cn = new CompositeNode(unknownKeyword);
        // Act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // Assert
        assertNull(result, "Result should be null when keyword is not registered");
        // Verify that an ErrorStatus containing the keyword appears
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty(), "An error status should have been added");
        boolean containsKeyword = statuses.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains(unknownKeyword));
        assertTrue(containsKeyword, "Error message should mention the unknown keyword");
    }

    /**
     * When the class name is present but cannot be instantiated as a
     * {@link CompositeConverter} (e.g., it does not extend the required type),
     * the method must return {@code null} and log an {@link ErrorStatus}.
     */
    @Test
    void testCreateCompositeConverterInstantiationFailure() {
        // Arrange
        String badKeyword = "bad";
        // Use a class that does NOT extend CompositeConverter (java.lang.String)
        converterMap.put(badKeyword, String.class.getName());
        compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        CompositeNode cn = new CompositeNode(badKeyword);
        // Act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // Assert
        assertNull(result, "Result should be null when instantiation fails");
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty(), "An error status should have been added");
        boolean containsBadKeyword = statuses.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains(badKeyword));
        assertTrue(containsBadKeyword, "Error message should mention the problematic keyword");
    }

    /**
     * Passing a {@code null} {@link CompositeNode} must result in a
     * {@link NullPointerException} because the method dereferences the node to
     * obtain its value.
     */
    @Test
    void testCreateCompositeConverter_NullNode() {
        // Arrange
        compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> compiler.createCompositeConverter(null), "Calling with a null CompositeNode should throw NullPointerException");
    }

    /**
     * If the {@code converterMap} field of the {@link Compiler} instance is
     * {@code null}, the method will attempt to call {@code get} on it and
     * therefore throw a {@link NullPointerException}.
     */
    @Test
    void testCreateCompositeConverter_NullConverterMap() {
        // Arrange
        // Pass null as the map to the constructor – the field becomes null.
        compiler = new Compiler<>(new Node(Node.LITERAL), null);
        compiler.setContext(context);
        CompositeNode cn = new CompositeNode("anyKeyword");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> compiler.createCompositeConverter(cn), "Calling with a null converterMap should throw NullPointerException");
    }

    /**
     * When the map contains a class name that does not exist, {@link OptionHelper}
     * throws a {@link ClassNotFoundException}. The method must catch the exception,
     * log an {@link ErrorStatus} and return {@code null}.
     */
    @Test
    void testCreateCompositeConverter_InvalidClassName() {
        // Arrange
        String keyword = "invalidClass";
        String bogusClassName = "non.existent.ClassName";
        converterMap.put(keyword, bogusClassName);
        compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        CompositeNode cn = new CompositeNode(keyword);
        // Act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // Assert
        assertNull(result, "Result should be null when class name is invalid");
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty(), "An error status should have been added");
        boolean containsKeyword = statuses.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains(keyword));
        assertTrue(containsKeyword, "Error message should mention the problematic keyword");
    }

    /**
     * When the map contains a class that exists but does not extend
     * {@link CompositeConverter}, a {@link ClassCastException} is thrown inside
     * the method. The method must catch it, log an {@link ErrorStatus} and return
     * {@code null}. This test uses {@link Integer} as the non‑composite class.
     */
    @Test
    void testCreateCompositeConverter_NonCompositeClass() {
        // Arrange
        String keyword = "nonComposite";
        // Integer does not extend CompositeConverter
        converterMap.put(keyword, Integer.class.getName());
        compiler = new Compiler<>(new Node(Node.LITERAL), converterMap);
        compiler.setContext(context);
        CompositeNode cn = new CompositeNode(keyword);
        // Act
        CompositeConverter<Object> result = compiler.createCompositeConverter(cn);
        // Assert
        assertNull(result, "Result should be null when class is not a CompositeConverter");
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty(), "An error status should have been added");
        boolean containsKeyword = statuses.stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains(keyword));
        assertTrue(containsKeyword, "Error message should mention the problematic keyword");
    }
}