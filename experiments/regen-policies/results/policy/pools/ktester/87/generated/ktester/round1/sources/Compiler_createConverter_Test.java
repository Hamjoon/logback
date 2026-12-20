package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class Compiler_createConverter_Test {

    private Map<String, String> converterMap;

    private ContextBase context;

    /**
     * A minimal {@link DynamicConverter} implementation used only for the
     * successful‑instantiation test.
     */
    public static class MyDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // Simple deterministic output – the actual content is not used in the tests
            return "myDynamic";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    /**
     * Second stub used for tests that need a distinct class (e.g., whitespace keyword).
     */
    public static class MySecondDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            return "second";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converterMap = new HashMap<>();
        context = new ContextBase();
    }

    @Test
    void createConverter_successfulInstantiation() {
        // arrange
        String keyword = "mykw";
        converterMap.put(keyword, MyDynamicConverter.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock the static OptionHelper method
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(MyDynamicConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenReturn(new MyDynamicConverter());
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNotNull(result, "Converter should be created");
            assertTrue(result instanceof MyDynamicConverter, "Returned instance should be of type MyDynamicConverter");
            // No error should have been added to the context
            assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be present for successful creation");
        }
    }

    @Test
    void createConverter_instantiationThrowsException() {
        // arrange
        String keyword = "badkw";
        converterMap.put(keyword, MyDynamicConverter.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock the static OptionHelper method to throw
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(MyDynamicConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenThrow(new RuntimeException("boom"));
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNull(result, "Converter should be null when instantiation fails");
            // Verify that an ErrorStatus was added containing the expected message
            boolean containsExpectedMessage = context.getStatusManager().getCopyOfStatusList().stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains("Failed to instantiate converter class") && s.getMessage().contains(MyDynamicConverter.class.getName()) && s.getMessage().contains(keyword));
            assertTrue(containsExpectedMessage, "An ErrorStatus with a proper message should be recorded");
        }
    }

    @Test
    void createConverter_unknownKeyword() {
        // arrange – do NOT put the keyword into the map
        String keyword = "unknownkw";
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // act
        DynamicConverter<Object> result = compiler.createConverter(kn);
        // assert
        assertNull(result, "Converter should be null for an unknown keyword");
        boolean containsExpectedMessage = context.getStatusManager().getCopyOfStatusList().stream().filter(s -> s instanceof ErrorStatus).anyMatch(s -> s.getMessage().contains("There is no conversion class registered for conversion word") && s.getMessage().contains(keyword));
        assertTrue(containsExpectedMessage, "An ErrorStatus indicating missing registration should be recorded");
    }

    @Test
    void createConverter_nullKeywordValue() {
        // arrange – keyword is null
        // No entry added to map (null key is not used)
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, "any"), converterMap);
        compiler.setContext(context);
        // mock SimpleKeywordNode to return null from getValue()
        SimpleKeywordNode kn = mock(SimpleKeywordNode.class);
        when(kn.getValue()).thenReturn(null);
        // act
        DynamicConverter<Object> result = compiler.createConverter(kn);
        // assert
        assertNull(result, "Result should be null when keyword is null");
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("There is no conversion class registered for conversion word [null]")), "ErrorStatus for null keyword should be recorded");
    }

    @Test
    void createConverter_keywordMappedToNullClassName() {
        // arrange – map contains a null class name
        String keyword = "nullClass";
        converterMap.put(keyword, null);
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // act
        DynamicConverter<Object> result = compiler.createConverter(kn);
        // assert
        assertNull(result, "Result should be null when class name is null");
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("There is no conversion class registered for conversion word [" + keyword + "]")), "ErrorStatus for null class name should be recorded");
    }

    @Test
    void createConverter_classDoesNotImplementDynamicConverter() {
        // arrange – map points to java.lang.String which does NOT implement DynamicConverter
        String keyword = "string";
        converterMap.put(keyword, String.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock OptionHelper to return a String instance
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(String.class.getName()), eq(DynamicConverter.class), eq(context))).thenReturn("I am not a converter");
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNull(result, "Result should be null when the loaded class is not a DynamicConverter");
            assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to instantiate converter class") && s.getMessage().contains(String.class.getName()) && s.getMessage().contains(keyword)), "ErrorStatus for ClassCastException should be recorded");
        }
    }

    @Test
    void createConverter_optionHelperReturnsNullInstance() {
        // arrange – map contains a valid class name but OptionHelper returns null
        String keyword = "nullInstance";
        String className = MyDynamicConverter.class.getName();
        converterMap.put(keyword, className);
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock OptionHelper to return null
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(className), eq(DynamicConverter.class), eq(context))).thenReturn(null);
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNull(result, "Result should be null when OptionHelper returns null");
            // No error status should be added because no exception was thrown
            assertTrue(context.getStatusManager().getCopyOfStatusList().isEmpty(), "No error status should be recorded when instantiation returns null");
        }
    }

    @Test
    void createConverter_nullSimpleKeywordNodeArgument() {
        // arrange
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, "any"), converterMap);
        compiler.setContext(context);
        // act & assert
        assertThrows(NullPointerException.class, () -> compiler.createConverter(null), "Calling createConverter with null SimpleKeywordNode should throw NPE");
    }

    @Test
    void createConverter_emptyKeywordString() {
        // arrange – empty string keyword not present in map
        String keyword = "";
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // act
        DynamicConverter<Object> result = compiler.createConverter(kn);
        // assert
        assertNull(result, "Result should be null for empty keyword not in map");
        assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("There is no conversion class registered for conversion word []")), "ErrorStatus for empty keyword should be recorded");
    }

    @Test
    void createConverter_whitespaceKeywordString() {
        // arrange – map contains a single space as key
        String keyword = " ";
        converterMap.put(keyword, MySecondDynamicConverter.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock OptionHelper to return the second stub
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(MySecondDynamicConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenReturn(new MySecondDynamicConverter());
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNotNull(result, "Converter should be created for whitespace keyword");
            assertTrue(result instanceof MySecondDynamicConverter, "Returned instance should be of type MySecondDynamicConverter");
        }
    }

    @Test
    void createConverter_multipleEntriesSelectCorrectClass() {
        // arrange – two entries, we request the second one
        String dateKeyword = "date";
        String levelKeyword = "level";
        converterMap.put(dateKeyword, MyDynamicConverter.class.getName());
        converterMap.put(levelKeyword, MySecondDynamicConverter.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, levelKeyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(levelKeyword);
        // mock OptionHelper for the level converter
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(MySecondDynamicConverter.class.getName()), eq(DynamicConverter.class), eq(context))).thenReturn(new MySecondDynamicConverter());
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNotNull(result, "Converter should be created for the selected keyword");
            assertTrue(result instanceof MySecondDynamicConverter, "Returned instance should correspond to the 'level' mapping");
        }
    }

    @Test
    void createConverter_nonStringKeywordValue() {
        // arrange – SimpleKeywordNode returns an Integer
        SimpleKeywordNode kn = mock(SimpleKeywordNode.class);
        // Integer, not String
        when(kn.getValue()).thenReturn(123);
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, "any"), converterMap);
        compiler.setContext(context);
        // act & assert
        assertThrows(ClassCastException.class, () -> compiler.createConverter(kn), "A non‑String keyword value should cause ClassCastException");
    }

    @Test
    void createConverter_nullConverterMapInCompiler() {
        // arrange – Compiler constructed with null converterMap
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, "any"), null);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode("any");
        // act & assert
        assertThrows(NullPointerException.class, () -> compiler.createConverter(kn), "Calling createConverter with a null converterMap should throw NPE");
    }

    @Test
    void createConverter_emptyClassNameStringLeadsToInstantiationException() {
        // arrange – map entry with empty class name
        String keyword = "empty";
        // empty string
        converterMap.put(keyword, "");
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        compiler.setContext(context);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock OptionHelper to throw ClassNotFoundException for empty class name
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(""), eq(DynamicConverter.class), eq(context))).thenThrow(new ClassNotFoundException("empty class name"));
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNull(result, "Result should be null when instantiation fails due to empty class name");
            assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to instantiate converter class") && s.getMessage().contains(keyword)), "ErrorStatus for instantiation failure should be recorded");
        }
    }

    @Test
    void createConverter_optionHelperThrowsNPEDueToNullContext() {
        // arrange – valid map entry but compiler's context is null
        String keyword = "date";
        converterMap.put(keyword, MyDynamicConverter.class.getName());
        Compiler<Object> compiler = new Compiler<>(new Node(Node.SIMPLE_KEYWORD, keyword), converterMap);
        // deliberately set a null context
        compiler.setContext(null);
        SimpleKeywordNode kn = new SimpleKeywordNode(keyword);
        // mock OptionHelper to throw NPE when context is null
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.instantiateByClassName(eq(MyDynamicConverter.class.getName()), eq(DynamicConverter.class), isNull(Context.class))).thenThrow(new NullPointerException("context is null"));
            // act
            DynamicConverter<Object> result = compiler.createConverter(kn);
            // assert
            assertNull(result, "Result should be null when OptionHelper throws NPE due to null context");
            assertTrue(context.getStatusManager().getCopyOfStatusList().stream().anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to instantiate converter class") && s.getMessage().contains(keyword)), "ErrorStatus for context‑related NPE should be recorded");
        }
    }
}
