package website.livingRoom.soliCatering.utile;

import java.util.regex.Pattern;

import kotlin.ranges.IntRange;

public abstract class ExpressionValidateur {
    //FIELD STATIC FOR PATTERN
    //LETTERS (WITH ACCENTS), DIGITS, APOSTROPHE, SPACE, HYPHEN AND DOT: "La Chaux-de-Fonds", "St. Gallen"
    private final static String GENERAL_PATTERN = "^[a-zA-Z_\\däöüÄÖÜùûÿàâæéèêëïîôœÙÛŸÀÂÆÉÈÊËÏÎÔŒ' .-]*$";
    private final static String NUMERO_RUE_PATTERN = "^\\d{1,6}$";
    private final static String CODE_POSTAL_PATTERN = "^\\d{4}$";
    private final static String DATE_PATTERN = "^(0?[1-9]|[12]\\d|3[01])/(0?[1-9]|1[0-2])/(19|20)\\d{2}$";
    private final static String HEURE_PATTERN = "^([01]?\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$";
    private final static String NOMBRE_PATTERN = "^\\d{1,3}$";
    private final static String PHONE_PATTERN = "^(0[1-9]\\d(\\s|)\\d\\d\\d(\\s|)\\d\\d(\\s|)\\d\\d)$|^((00|\\+)[1-9]\\d(\\s|)\\d\\d(\\s|)\\d\\d\\d(\\s|)\\d\\d(\\s|)\\d\\d)$";
    private final static String EMAIL_PATTERN = "(?:[a-z\\d!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z\\d!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\n" +
            "\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z\\d](?:[a-z\\d-]*[a-z\\d])?\\.)+[a-z\\d](?:[a-z\\d-]*[a-z\\d])?|\n" +
            "\\[(?:(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(?:25[0-5]|2[0-4]\\d|[01]?\\d\\d?|[a-z\\d-]*[a-z\\d]:\n" +
            "(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)])";

    //METHODE TO COMPILE AND MATCH STRING WITH REGULAR EXPRESSION
    public static boolean validNom(String value) {
        return Pattern.matches(GENERAL_PATTERN, value) && new IntRange(1, 35).contains(value.length());
    }

    public static boolean validPrenom(String value) {
        return Pattern.matches(GENERAL_PATTERN, value) && new IntRange(1, 35).contains(value.length());
    }

    public static boolean validRue(String value) {
        return Pattern.matches(GENERAL_PATTERN, value) && new IntRange(1, 69).contains(value.length());
    }

    public static boolean validNumRue(String value) {
        return Pattern.matches(NUMERO_RUE_PATTERN, value);
    }

    public static boolean validCodePostal(String value) {
        return Pattern.matches(CODE_POSTAL_PATTERN, value);
    }

    public static boolean validVille(String value) {
        return Pattern.matches(GENERAL_PATTERN, value) && new IntRange(1, 69).contains(value.length());
    }

    public static boolean validEmail(String value) {
        return Pattern.matches(EMAIL_PATTERN, value) && new IntRange(1, 250).contains(value.length());
    }

    public static boolean validPhone(String value) {
        return Pattern.matches(PHONE_PATTERN, value);
    }

    public static boolean validDate(String value) {
        return Pattern.matches(DATE_PATTERN, value);
    }

    public static boolean validHeure(String value) {
        return Pattern.matches(HEURE_PATTERN, value);
    }

    //THE REMARK IS OPTIONAL AND FREE TEXT (PUNCTUATION ALLOWED), ONLY LIMITED TO 500 CHARACTERS
    //AS SAID BY THE ERROR MESSAGE. BEFORE, A COMMA OR A DOT MADE THE WHOLE FORM INVALID
    public static boolean validRemarque(String value) {
        return value == null || value.length() <= 500;
    }

    public static boolean validNombre(String value) {
        if (Pattern.matches(NOMBRE_PATTERN, value)) {
            return Short.parseShort(value) < 1000 && Short.parseShort(value) > 29;
        } else return false;
    }


}
