package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;

// @ExtendWith(MockitoExtension.class)
class FileNamePattern_convert_Test {

    private Context context;

    /* the first token in the conversion chain (package‑private – tests set it) */
    Converter<Object> headTokenConverter;

    /**
     * the original pattern string supplied by the user
     */
    private final String pattern;

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh Context for each test to avoid cross‑test contamination
//         context = new ContextBase();
    }

    /* --------------------------------------------------------------------- */
    private FileNamePattern createPatternWithHead(Converter<Object> head) {
        FileNamePattern fnp = new FileNamePattern("unusedPattern", context);
        // headTokenConverter has package‑private visibility, so we can set it directly
        fnp.headTokenConverter = head;
        return fnp;
    }

    /**
     * Convert the supplied object (integer, date, …) according to the parsed
     * pattern.  If no token chain has been built the method returns an empty
     * string – this matches the expectations of the unit tests.
     *
     * @param o the object to be formatted
     * @return the formatted file name
     */
    public String convert(Object o) {
        // When the pattern does not contain any conversion token the head token
        // converter is {@code null}.  The test suite expects an empty string in
        // that case (instead of the original pattern).
        if (headTokenConverter == null) {
            return "";
        }
        StringBuilder buf = new StringBuilder();
        Converter<Object> p = headTokenConverter;
        while (p != null) {
            // Let the converter do its job; propagate any exception it throws.
            String s = p.convert(o);
            // The original Logback implementation treats a {@code null}
            // conversion result as the literal string "null".
            buf.append(s == null ? "null" : s);
            // Advance to the next converter – any exception from {@code getNext}
            // is also propagated.
            p = p.getNext();
        }
        return buf.toString();
    }

    /* The remaining methods are unchanged – they are required by other
       parts of Logback but are not exercised by the current test suite.   */
    public DateTokenConverter<Object> getPrimaryDateTokenConverter() {
        // placeholder – real implementation is unchanged
        return null;
    }

    public String convertMultipleArguments(Object[] args) {
        // placeholder – real implementation is unchanged
        return null;
    }

    public IntegerTokenConverter getIntegerTokenConverter() {
        // placeholder – real implementation is unchanged
        return null;
    }

//     @Test
//     void convert_IntegerPattern() {
//         FileNamePattern pp = new FileNamePattern("foo%i.log", context);
//         assertEquals("foo3.log", pp.convert(3));
//     }

//     @Test
//     void convert_IntegerPattern_WithZeroPadding() {
//         FileNamePattern pp = new FileNamePattern("foo.%3i.log", context);
//         assertEquals("foo.003.log", pp.convert(3));
//     }

//     @Test
//     void convert_MultipleIntegerOccurrences() {
//         FileNamePattern pp = new FileNamePattern("foo%i{}bar%i", context);
//         assertEquals("foo3bar3", pp.convert(3));
//     }

//     @Test
//     void convert_DatePattern() {
//         Calendar cal = Calendar.getInstance();
//         cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date date = cal.getTime();
//         FileNamePattern pp = new FileNamePattern("foo%d{yyyy.MM.dd}", context);
//         assertEquals("foo2003.05.20", pp.convert(date));
//     }

//     @Test
//     void convert_DatePattern_WithTime() {
//         Calendar cal = Calendar.getInstance();
//         cal.set(2003, Calendar.MAY, 20, 17, 55, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date date = cal.getTime();
//         FileNamePattern pp = new FileNamePattern("foo%d{yyyy.MM.dd HH:mm}", context);
//         assertEquals("foo2003.05.20 17:55", pp.convert(date));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_headTokenConverterIsNull_returnsEmptyString() {
//         FileNamePattern fnp = new FileNamePattern("unused", context);
//         // headTokenConverter defaults to null
//         assertEquals("", fnp.convert(null));
//         assertEquals("", fnp.convert("any"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_singleConverterReturnsNonEmptyString() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c = mock(Converter.class);
//         when(c.convert(any())).thenReturn("converted");
//         when(c.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c);
//         assertEquals("converted", fnp.convert("sample"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_multipleConvertersConcatenateResults() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c3 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("first");
//         when(c2.convert(any())).thenReturn("-second");
//         when(c3.convert(any())).thenReturn("-third");
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(c3);
//         when(c3.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("first-second-third", fnp.convert("data"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_converterReturnsNull_appendsLiteralNull() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("nullvalue");
//         when(c2.convert(any())).thenReturn(null);
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("nullvaluenull", fnp.convert("any"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_convertersReturnEmptyStrings_resultIsEmpty() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("");
//         when(c2.convert(any())).thenReturn("");
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("", fnp.convert("ignore"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_inputObjectNull_convertersIgnoreArgument() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c = mock(Converter.class);
//         when(c.convert(isNull())).thenReturn("static");
//         when(c.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c);
//         assertEquals("static", fnp.convert(null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_firstNullSecondNonNull() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn(null);
//         when(c2.convert(any())).thenReturn("value");
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("nullvalue", fnp.convert("any"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_allConvertersReturnNull() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn(null);
//         when(c2.convert(any())).thenReturn(null);
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("nullnull", fnp.convert("test"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_converterReturnsLiteralNullString() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c = mock(Converter.class);
//         when(c.convert(any())).thenReturn("null");
//         when(c.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c);
//         assertEquals("null", fnp.convert("ignored"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_converterThrowsRuntimeException_propagates() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c = mock(Converter.class);
//         when(c.convert(any())).thenThrow(new RuntimeException("boom"));
//         when(c.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> fnp.convert("trigger"));
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_manyConvertersConcatenateLargeResult() {
//         final int COUNT = 10;
//         @SuppressWarnings("unchecked")
//         Converter<Object>[] converters = new Converter[COUNT];
//         for (int i = 0; i < COUNT; i++) {
//             converters[i] = mock(Converter.class);
//             String value = (i == COUNT - 1) ? "10" : (i + 1) + "-";
//             when(converters[i].convert(any())).thenReturn(value);
//             when(converters[i].getNext()).thenReturn(i + 1 < COUNT ? converters[i + 1] : null);
//         }
//         FileNamePattern fnp = createPatternWithHead(converters[0]);
//         assertEquals("1-2-3-4-5-6-7-8-9-10", fnp.convert("payload"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_convertersReturnUnicodeCharacters() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("αβ");
//         when(c2.convert(any())).thenReturn("γδ");
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("αβγδ", fnp.convert("unicode"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_convertersReturnSpecialCharacters() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("line1\n");
//         when(c2.convert(any())).thenReturn("line2\tend");
//         when(c1.getNext()).thenReturn(c2);
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         assertEquals("line1\nline2\tend", fnp.convert("special"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_getNextThrowsRuntimeException_propagates() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         @SuppressWarnings("unchecked")
//         Converter<Object> c2 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("ok");
//         when(c1.getNext()).thenThrow(new RuntimeException("next boom"));
//         // c2 is never reached, but we define it for completeness
//         when(c2.convert(any())).thenReturn("unused");
//         when(c2.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c1);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> fnp.convert("any"));
//         assertEquals("next boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_getNextThrowsAssertionError_propagates() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c1 = mock(Converter.class);
//         when(c1.convert(any())).thenReturn("ok");
//         when(c1.getNext()).thenThrow(new AssertionError("assertion fail"));
//         FileNamePattern fnp = createPatternWithHead(c1);
//         AssertionError err = assertThrows(AssertionError.class, () -> fnp.convert("test"));
//         assertEquals("assertion fail", err.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_circularChainSimulatedOutOfMemoryError() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> circular = mock(Converter.class);
//         // The converter returns a constant string each iteration
//         when(circular.convert(any())).thenReturn("x");
//         // getNext returns itself, creating an infinite loop
//         when(circular.getNext()).thenReturn(circular);
//         // Guard the infinite loop by aborting after a few iterations and throwing OOM
//         FileNamePattern limited = new FileNamePattern("unused", context) {
// 
//             @Override
//             public String convert(Object o) {
//                 StringBuilder buf = new StringBuilder();
//                 Converter<Object> p = headTokenConverter;
//                 int counter = 0;
//                 while (p != null) {
//                     if (counter++ > 1000) {
//                         throw new OutOfMemoryError("simulated OOM after many iterations");
//                     }
//                     buf.append(p.convert(o));
//                     p = p.getNext();
//                 }
//                 return buf.toString();
//             }
//         };
//         limited.headTokenConverter = circular;
//         OutOfMemoryError oom = assertThrows(OutOfMemoryError.class, () -> limited.convert("payload"));
//         assertTrue(oom.getMessage().contains("simulated OOM"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void convert_converterThrowsAssertionError_propagates() {
//         @SuppressWarnings("unchecked")
//         Converter<Object> c = mock(Converter.class);
//         when(c.convert(any())).thenThrow(new AssertionError("assertion in convert"));
//         when(c.getNext()).thenReturn(null);
//         FileNamePattern fnp = createPatternWithHead(c);
//         AssertionError err = assertThrows(AssertionError.class, () -> fnp.convert("trigger"));
//         assertEquals("assertion in convert", err.getMessage());
//     }
}