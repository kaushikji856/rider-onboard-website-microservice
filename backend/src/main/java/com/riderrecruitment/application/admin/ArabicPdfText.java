package com.riderrecruitment.application.admin;

final class ArabicPdfText {

    private ArabicPdfText() {
    }

    static String prepare(String text, boolean arabic) {
        if (!arabic || text == null || text.isBlank()) {
            return text == null ? "" : text;
        }
        return reverseArabicRuns(reshape(text));
    }

    private static String reshape(String text) {
        StringBuilder output = new StringBuilder(text.length());
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char current = chars[i];
            if (!isArabicLetter(current)) {
                output.append(current);
                continue;
            }
            boolean connectPrev = i > 0 && connectsToNext(chars[i - 1]) && connectsToPrev(current);
            boolean connectNext = i < chars.length - 1 && connectsToNext(current) && connectsToPrev(chars[i + 1]);
            output.append(presentationForm(current, connectPrev, connectNext));
        }
        return output.toString();
    }

    private static String reverseArabicRuns(String text) {
        StringBuilder output = new StringBuilder(text.length());
        int index = 0;
        while (index < text.length()) {
            if (!isArabicPresentation(text.charAt(index))) {
                output.append(text.charAt(index));
                index++;
                continue;
            }
            int end = index + 1;
            while (end < text.length() && (isArabicPresentation(text.charAt(end)) || text.charAt(end) == ' ')) {
                end++;
            }
            for (int i = end - 1; i >= index; i--) {
                output.append(text.charAt(i));
            }
            index = end;
        }
        return output.toString();
    }

    private static boolean isArabicLetter(char value) {
        return value >= 0x0621 && value <= 0x064A;
    }

    private static boolean isArabicPresentation(char value) {
        return isArabicLetter(value) || (value >= 0xFE70 && value <= 0xFEFF);
    }

    private static boolean connectsToPrev(char value) {
        return isArabicLetter(value) && value != 0x0621 && value != 0x0622 && value != 0x0623
                && value != 0x0624 && value != 0x0625 && value != 0x0627 && value != 0x0629
                && value != 0x062F && value != 0x0630 && value != 0x0631 && value != 0x0632
                && value != 0x0648 && value != 0x0649;
    }

    private static boolean connectsToNext(char value) {
        return isArabicLetter(value) && value != 0x0621;
    }

    private static char presentationForm(char value, boolean prev, boolean next) {
        int index = value - 0x0621;
        if (index < 0 || index >= FORMS.length) {
            return value;
        }
        char[] forms = FORMS[index];
        if (prev && next && forms[3] != 0) {
            return forms[3];
        }
        if (prev && forms[1] != 0) {
            return forms[1];
        }
        if (next && forms[2] != 0) {
            return forms[2];
        }
        return forms[0] == 0 ? value : forms[0];
    }

    // isolated, final, initial, medial
    private static final char[][] FORMS = {
            {0xFE80, 0, 0, 0},
            {0xFE81, 0xFE82, 0, 0},
            {0xFE83, 0xFE84, 0, 0},
            {0xFE85, 0xFE86, 0, 0},
            {0xFE87, 0xFE88, 0, 0},
            {0xFE89, 0xFE8A, 0xFE8B, 0xFE8C},
            {0xFE8D, 0xFE8E, 0, 0},
            {0xFE8F, 0xFE90, 0xFE91, 0xFE92},
            {0xFE93, 0xFE94, 0, 0},
            {0xFE95, 0xFE96, 0xFE97, 0xFE98},
            {0xFE99, 0xFE9A, 0xFE9B, 0xFE9C},
            {0xFE9D, 0xFE9E, 0xFE9F, 0xFEA0},
            {0xFEA1, 0xFEA2, 0xFEA3, 0xFEA4},
            {0xFEA5, 0xFEA6, 0xFEA7, 0xFEA8},
            {0xFEA9, 0xFEAA, 0, 0},
            {0xFEAB, 0xFEAC, 0, 0},
            {0xFEAD, 0xFEAE, 0, 0},
            {0xFEAF, 0xFEB0, 0, 0},
            {0xFEB1, 0xFEB2, 0xFEB3, 0xFEB4},
            {0xFEB5, 0xFEB6, 0xFEB7, 0xFEB8},
            {0xFEB9, 0xFEBA, 0xFEBB, 0xFEBC},
            {0xFEBD, 0xFEBE, 0xFEBF, 0xFEC0},
            {0xFEC1, 0xFEC2, 0xFEC3, 0xFEC4},
            {0xFEC5, 0xFEC6, 0xFEC7, 0xFEC8},
            {0xFEC9, 0xFECA, 0xFECB, 0xFECC},
            {0xFECD, 0xFECE, 0xFECF, 0xFED0},
            {0x063B, 0, 0, 0},
            {0x063C, 0, 0, 0},
            {0x063D, 0, 0, 0},
            {0x063E, 0, 0, 0},
            {0x063F, 0, 0, 0},
            {0x0640, 0x0640, 0x0640, 0x0640},
            {0xFED1, 0xFED2, 0xFED3, 0xFED4},
            {0xFED5, 0xFED6, 0xFED7, 0xFED8},
            {0xFED9, 0xFEDA, 0xFEDB, 0xFEDC},
            {0xFEDD, 0xFEDE, 0xFEDF, 0xFEE0},
            {0xFEE1, 0xFEE2, 0xFEE3, 0xFEE4},
            {0xFEE5, 0xFEE6, 0xFEE7, 0xFEE8},
            {0xFEE9, 0xFEEA, 0xFEEB, 0xFEEC},
            {0xFEED, 0xFEEE, 0, 0},
            {0xFEEF, 0xFEF0, 0, 0},
            {0xFEF1, 0xFEF2, 0xFEF3, 0xFEF4}
    };
}
