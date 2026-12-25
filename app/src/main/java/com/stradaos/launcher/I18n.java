package com.stradaos.launcher;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * English-only string lookup for HondaOS (loads assets/i18n/en.txt and maps internal keys to English).
 */
public class I18n {
    static final String lang = "en";
    static final Locale loc = Locale.US;
    static final Locale num = Locale.US;
    private static boolean loaded;
    private static final HashMap<String, String> map = new HashMap<String, String>();
    private static final List<Pat> pats = new ArrayList<Pat>();
    private static final HashMap<String, String> cache = new HashMap<String, String>();
    private static boolean audit;
    private static final java.util.HashSet<String> missed = new java.util.HashSet<String>();
    private static final java.util.regex.Pattern WORD = java.util.regex.Pattern.compile("[a-záéíóúñ]{3,}");

    private static class Pat {
        Pattern re;
        String out;
        int lit;
    }

    static synchronized void init(Context c, SharedPreferences p) {
        if (loaded) return;
        loaded = true;
        audit = c != null && c.getPackageName().endsWith(".debug");
        missed.clear();
        map.clear();
        pats.clear();
        cache.clear();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open("i18n/en.txt"), "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) {
                if (line.length() == 0 || line.startsWith("#")) continue;
                int tab = line.indexOf('\t');
                if (tab <= 0) continue;
                String k = line.substring(0, tab).replace("\\n", "\n");
                String t = line.substring(tab + 1).replace("\\n", "\n");
                if (k.contains("{}")) addPattern(k, t);
                else map.put(k, t);
            }
            r.close();
        } catch (Throwable e) {
            Guard.log("Failed to load English strings: " + e);
        }
        java.util.Collections.sort(pats, new java.util.Comparator<Pat>() {
            public int compare(Pat a, Pat b) { return b.lit - a.lit; }
        });
    }

    private static void addPattern(String k, String t) {
        StringBuilder re = new StringBuilder("^");
        String[] parts = k.split("\\{\\}", -1);
        int lit = 0;
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) re.append("(.+?)");
            re.append(Pattern.quote(parts[i]));
            lit += parts[i].length();
        }
        re.append("$");
        Pat p = new Pat();
        p.re = Pattern.compile(re.toString(), Pattern.DOTALL);
        p.out = t;
        p.lit = lit;
        pats.add(p);
    }

    /** Replaces visible app name without breaking translation keys or GitHub URLs. */
    static String brand(String s) {
        if (s == null || s.length() == 0) return s;
        if (s.indexOf("StradaOS") < 0 && s.indexOf("STRADAOS") < 0) return s;
        return s.replace("StradaOS", "HondaOS")
                .replace("STRADAOS", "HONDAOS")
                .replace("konainm/HondaOS", "konainm/StradaOS")
                .replace("lordnordic-debug/HondaOS", "lordnordic-debug/StradaOS");
    }

    static String t(CharSequence cs) {
        if (cs == null) return null;
        String s = cs.toString();
        if (s.length() == 0) return s;
        return brand(tr(s, 0));
    }

    static synchronized boolean has(String s) {
        if (s != null && map.containsKey(s)) return true;
        return s != null && !tr(s, 0).equals(s);
    }

    static String lines(String s) {
        if (s == null) return null;
        String[] ls = s.split("\n", -1);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < ls.length; i++) {
            if (i > 0) b.append('\n');
            String l = ls[i];
            boolean timed = l.length() > 9 && l.charAt(2) == ':' && l.charAt(5) == ':' && l.charAt(8) == ' ' && Character.isDigit(l.charAt(0));
            b.append(l.length() == 0 ? "" : timed ? l.substring(0, 9) + t(l.substring(9)) : t(l));
        }
        return b.toString();
    }

    static String f(String key, Object... args) {
        return String.format(num, t(key), args);
    }

    private static synchronized String tr(String s, int depth) {
        String hit = map.get(s);
        if (hit != null) return hit;
        if (depth > 5 || s.length() > 2000) return s;
        String c = cache.get(s);
        if (c != null) return c;
        String out = s;
        String trim = s.trim();
        if (trim.length() != s.length() && trim.length() > 0) {
            String in = tr(trim, depth + 1);
            if (!in.equals(trim)) out = s.replace(trim, in);
        }
        if (out == s) {
            for (Pat p : pats) {
                Matcher m = p.re.matcher(s);
                if (!m.matches()) continue;
                String r = p.out;
                int seq = 0;
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < r.length(); i++) {
                    char ch = r.charAt(i);
                    if (ch == '{' && i + 1 < r.length()) {
                        int close = r.indexOf('}', i);
                        if (close > i) {
                            String inner = r.substring(i + 1, close);
                            int g = -1;
                            if (inner.length() == 0) g = ++seq;
                            else try { g = Integer.parseInt(inner); } catch (NumberFormatException ignored) { }
                            if (g >= 1 && g <= m.groupCount()) {
                                sb.append(tr(m.group(g), depth + 1));
                                i = close;
                                continue;
                            }
                        }
                    }
                    sb.append(ch);
                }
                out = sb.toString();
                break;
            }
        }
        if (out == s && depth < 5) {
            if (s.indexOf('\n') >= 0) {
                String[] ls = s.split("\n", -1);
                StringBuilder sb = new StringBuilder();
                boolean chg = false;
                for (int i = 0; i < ls.length; i++) {
                    if (i > 0) sb.append('\n');
                    String p = ls[i];
                    String tp = p.length() == 0 ? "" : tr(p, depth + 1);
                    if (!tp.equals(p)) chg = true;
                    sb.append(tp);
                }
                if (chg) out = sb.toString();
            } else if (s.indexOf(" · ") >= 0) {
                String[] ps = s.split(" · ", -1);
                StringBuilder sb = new StringBuilder();
                boolean chg = false;
                for (int i = 0; i < ps.length; i++) {
                    if (i > 0) sb.append(" · ");
                    String tp = ps[i].length() == 0 ? "" : tr(ps[i], depth + 1);
                    if (!tp.equals(ps[i])) chg = true;
                    sb.append(tp);
                }
                if (chg) out = sb.toString();
            } else {
                int col = s.indexOf(": ");
                if (col > 0 && col < s.length() - 2 && !s.startsWith("http:") && !s.startsWith("https:") && !s.startsWith("asset:")) {
                    String l = s.substring(0, col), r = s.substring(col + 2);
                    String tl = tr(l, depth + 1), tr2 = tr(r, depth + 1);
                    if (!tl.equals(l) || !tr2.equals(r)) out = tl + ": " + tr2;
                }
            }
        }
        if (audit && out.equals(s) && missed.size() < 3000 && WORD.matcher(s).find() && missed.add(s))
            android.util.Log.w("StradaI18n", lang + "\t" + s.replace("\n", "\\n"));
        if (cache.size() > 3000) cache.clear();
        cache.put(s, out);
        return out;
    }

    static String integer(long v) {
        return java.text.NumberFormat.getIntegerInstance(num).format(v);
    }

    static java.text.DateFormat latin(java.text.DateFormat df) {
        return df;
    }

    static java.text.SimpleDateFormat sdf(String pattern) {
        return new java.text.SimpleDateFormat(pattern, loc);
    }

    static String datePattern() {
        return "EEEE, MMMM d";
    }
}
