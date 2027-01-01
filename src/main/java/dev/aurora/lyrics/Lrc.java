package dev.aurora.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the usual .lrc format: one or more [mm:ss.xx] stamps followed by the line. */
public final class Lrc {
    private Lrc() {}

    public record Line(float time, String text) {}

    private static final Pattern STAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2}(?:[.,:]\\d{1,3})?)]");

    public static List<Line> parse(List<String> rows) {
        List<Line> lines = new ArrayList<>();
        List<Float> times = new ArrayList<>();
        for (String row : rows) {
            row = row.replace("\uFEFF", "").strip();
            times.clear();
            Matcher m = STAMP.matcher(row);
            int end = 0;
            while (m.find() && m.start() == end) {
                float seconds = Float.parseFloat(m.group(2).replace(',', '.').replaceFirst(":", "."));
                times.add(Integer.parseInt(m.group(1)) * 60 + seconds);
                end = m.end();
            }
            if (times.isEmpty()) continue;
            // Word-level stamps of the enhanced format are not used.
            String text = row.substring(end).replaceAll("<[\\d:.]+>", "").strip();
            for (float time : times) lines.add(new Line(time, text));
        }
        lines.sort(Comparator.comparing(Line::time));
        return lines;
    }
}
