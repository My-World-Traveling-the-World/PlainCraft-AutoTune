package local.plaincraftautotune;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 启动调优、护栏和菜单共用一次写入的备份与替换规则。 */
final class ConfigFiles {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().serializeNulls().create();
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private final Path backupDir;
    private final boolean writeBackups;

    ConfigFiles(Path configDir, boolean writeBackups) {
        this.backupDir = configDir.resolve("codex-backups");
        this.writeBackups = writeBackups;
    }

    static JsonObject readJson(Path path) throws IOException {
        if (Files.notExists(path)) return new JsonObject();
        return parseObject(path, Files.readString(path, StandardCharsets.UTF_8));
    }

    private static JsonObject parseObject(Path path, String text) throws IOException {
        try {
            JsonElement root = JsonParser.parseString(text);
            if (root.isJsonObject()) return root.getAsJsonObject();
            throw new IOException("配置根节点必须是 JSON 对象 " + path);
        } catch (JsonParseException failure) {
            throw new IOException("配置解析失败 " + path, failure);
        }
    }

    boolean writeJson(Path path, JsonObject updated) throws IOException {
        String original = null;
        if (!Files.notExists(path)) {
            original = Files.readString(path, StandardCharsets.UTF_8);
            if (updated.equals(parseObject(path, original))) return false;
        }
        return write(path, original, GSON.toJson(updated) + System.lineSeparator());
    }

    boolean updateAssignments(Path path, Map<String, String> changes, boolean toml) throws IOException {
        return updateAssignments(path, changes, toml, Set.of());
    }

    boolean updateAssignments(Path path, Map<String, String> changes, boolean toml,
                              Set<String> requiredRootKeys) throws IOException {
        if (changes.isEmpty()) return false;
        String original = Files.notExists(path) ? null : Files.readString(path, StandardCharsets.UTF_8);
        String updated = original == null ? "" : original;
        String separator = updated.contains("\r\n") ? "\r\n" : "\n";
        for (var entry : changes.entrySet()) {
            String key = entry.getKey();
            Pattern pattern = Pattern.compile("(?m)^(\\h*" + Pattern.quote(key) + "\\h*"
                    + (toml ? "=" : "(?:[=:]|\\h)") + "\\h*)[^\\r\\n]*");
            Matcher matcher = pattern.matcher(updated);
            if (matcher.find()) {
                updated = matcher.replaceAll("$1" + Matcher.quoteReplacement(entry.getValue()));
            } else if (requiredRootKeys.contains(key)) {
                // TOML appended after a [table] would configure that table instead of the root.
                updated = key + " = " + entry.getValue() + separator + updated;
            } else if (!toml) {
                if (!updated.isEmpty() && !updated.endsWith("\n") && !updated.endsWith("\r")) updated += separator;
                updated += key + "=" + entry.getValue() + separator;
            }
        }
        return write(path, original, updated);
    }

    boolean write(Path path, String original, String updated) throws IOException {
        if (updated.equals(original)) return false;
        Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temporary, updated, StandardCharsets.UTF_8);
            if (original == null ? !Files.notExists(path) : !original.equals(Files.readString(path, StandardCharsets.UTF_8))) {
                throw new IOException("配置保存期间文件内容已改变 " + path);
            }
            if (writeBackups && original != null) {
                Files.createDirectories(backupDir);
                // 两个 preLaunch 入口可能在同一秒编辑同一个文件，分别保留写入前的内容。
                String prefix = path.getFileName() + "." + STAMP.format(LocalDateTime.now()) + ".";
                Path backup = Files.createTempFile(backupDir, prefix, ".plaincraft-autotune.bak");
                Files.writeString(backup, original, StandardCharsets.UTF_8);
            }
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
