package studio.veyl.vsbroadcast;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public final class MessageFormatter {
    private static final Pattern HEX = Pattern.compile("(?i)(?:&#|<#|#)([0-9a-f]{6})>?");
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder().character('&').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    private MessageFormatter() {}
    public static Component format(String input) {
        if (input == null || input.isEmpty()) return Component.empty();
        String normalized = input.replace("<#", "&#").replace(">", "");
        Matcher matcher = HEX.matcher(normalized);
        StringBuffer converted = new StringBuffer();
        while (matcher.find()) {
            StringBuilder code = new StringBuilder("&x");
            for (char c : matcher.group(1).toCharArray()) code.append('&').append(c);
            matcher.appendReplacement(converted, Matcher.quoteReplacement(code.toString()));
        }
        matcher.appendTail(converted);
        String result = converted.toString();
        if (!result.startsWith("&") && !result.startsWith("§")) result = "&f" + result;
        return LEGACY.deserialize(result);
    }
}