package ch.qos.logback.core.encoder;

class ByteArrayUtil {

    /**
     * Convert a hexadecimal string to a byte array.
     *
     * @param hex the hexadecimal string; must not be {@code null}
     * @return a new byte array containing the decoded bytes
     * @throws NullPointerException   if {@code hex} is {@code null}
     * @throws NumberFormatException  if {@code hex} contains characters that are not
     *                                 valid hexadecimal digits
     */
    public static byte[] hexStringToByteArray(String hex) {
        if (hex == null) {
            throw new NullPointerException("Input string must not be null");
        }
        int len = hex.length();
        // Validate characters – only 0‑9, a‑f, A‑F are accepted.
        for (int i = 0; i < len; i++) {
            char c = hex.charAt(i);
            if (!isHexChar(c)) {
                throw new NumberFormatException("Invalid hex character: '" + c + "'");
            }
        }
        // If the length is odd, the last character is ignored.
        int byteCount = len / 2;
        byte[] result = new byte[byteCount];
        int resultIdx = 0;
        for (int i = 0; i + 1 < len; i += 2) {
            int high = Character.digit(hex.charAt(i), 16);
            int low = Character.digit(hex.charAt(i + 1), 16);
            result[resultIdx++] = (byte) ((high << 4) + low);
        }
        return result;
    }

    private static boolean isHexChar(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }
}
