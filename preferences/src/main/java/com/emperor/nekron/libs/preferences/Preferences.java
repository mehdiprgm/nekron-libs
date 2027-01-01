package com.emperor.nekron.libs.preferences;

import com.emperor.nekron.libs.preferences.codec.GsonCodec;
import com.emperor.nekron.libs.preferences.exception.PreferencesLoadException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.*;

/**
 * A file-backed preferences store that persists key-value pairs to disk and
 * provides typed accessors, transactional editing, and asynchronous writes.
 *
 * @author Mehdi Lavasani (zenDEv2)
 * @version 1.0
 * @since 25
 */
public final class Preferences {
    private static final Map<Path, SharedState> registry = new ConcurrentHashMap<>();

    private final SharedState state;
    private final GsonCodec codec;

    /**
     * Creates a preferences instance backed by the given file using the default codec.
     *
     * @param filePath the path to the preferences file
     * @throws IOException if the file cannot be loaded or created
     */
    public Preferences(String filePath) throws IOException {
        this(filePath, new GsonCodec());
    }

    /**
     * Creates a preferences instance backed by the given file using the specified codec.
     *
     * @param filePath the path to the preferences file
     * @param codec    the codec used to encode and decode object values
     * @throws IOException if the file cannot be loaded or created
     */
    public Preferences(String filePath, GsonCodec codec) throws IOException {
        this.codec = Objects.requireNonNull(codec);
        Path path = Path.of(filePath).toAbsolutePath().normalize();

        try {
            state = registry.computeIfAbsent(path, key -> {
                try {
                    return new SharedState(key);
                } catch (IOException e) {
                    throw new PreferencesLoadException(e);
                }
            });
        } catch (PreferencesLoadException e) {
            throw e.getCause();
        }
    }

    /**
     * Returns the string value associated with the given key.
     *
     * @param key          the key to look up
     * @param defaultValue the value returned when the key is not present
     * @return the stored string value, or {@code defaultValue} if absent
     */
    public String getString(String key, String defaultValue) {
        synchronized (state.lock) {
            return state.properties.getOrDefault(key, defaultValue);
        }
    }

    /**
     * Returns the boolean value associated with the given key.
     *
     * @param key          the key to look up
     * @param defaultValue the value returned when the key is absent or not a valid boolean
     * @return the stored boolean value, or {@code defaultValue} if absent or invalid
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getString(key, null);

        if (value == null) {
            return defaultValue;
        }

        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(value);
        }

        return defaultValue;
    }

    /**
     * Returns the integer value associated with the given key.
     *
     * @param key          the key to look up
     * @param defaultValue the value returned when the key is absent or not a valid integer
     * @return the stored integer value, or {@code defaultValue} if absent or invalid
     */
    public int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getString(key, null));
        } catch (NumberFormatException | NullPointerException e) {
            return defaultValue;
        }
    }

    /**
     * Returns the long value associated with the given key.
     *
     * @param key          the key to look up
     * @param defaultValue the value returned when the key is absent or not a valid long
     * @return the stored long value, or {@code defaultValue} if absent or invalid
     */
    public long getLong(String key, long defaultValue) {
        try {
            return Long.parseLong(getString(key, null));
        } catch (NumberFormatException | NullPointerException e) {
            return defaultValue;
        }
    }

    /**
     * Returns the float value associated with the given key.
     *
     * @param key          the key to look up
     * @param defaultValue the value returned when the key is absent or not a valid float
     * @return the stored float value, or {@code defaultValue} if absent or invalid
     */
    public float getFloat(String key, float defaultValue) {
        try {
            return Float.parseFloat(getString(key, null));
        } catch (NumberFormatException | NullPointerException e) {
            return defaultValue;
        }
    }

    /**
     * Returns the object value associated with the given key, decoded into the requested type.
     *
     * @param key  the key to look up
     * @param type the class representing the desired object type
     * @param <T>  the object type
     * @return the decoded object, or {@code null} if the key is absent
     */
    public <T> T getObject(String key, Class<T> type) {
        String value = getString(key, null);
        if (value == null) {
            return null;
        }

        return codec.decode(value, type);
    }

    /**
     * Returns the object value associated with the given key, decoded into the requested type,
     * or the provided default value when absent.
     *
     * @param key          the key to look up
     * @param type         the class representing the desired object type
     * @param defaultValue the value returned when the key is absent
     * @param <T>          the object type
     * @return the decoded object, or {@code defaultValue} if the key is absent
     */
    public <T> T getObject(String key, Class<T> type, T defaultValue) {
        T value = getObject(key, type);
        return value != null ? value : defaultValue;
    }

    /**
     * Checks whether the given key exists in the preferences.
     *
     * @param key the key to check
     * @return {@code true} if the key is present, {@code false} otherwise
     */
    public boolean contains(String key) {
        synchronized (state.lock) {
            return state.properties.containsKey(key);
        }
    }

    /**
     * Returns an unmodifiable snapshot of all key-value pairs currently stored.
     *
     * @return a map containing all stored key-value pairs
     */
    public Map<String, String> getAll() {
        synchronized (state.lock) {
            return Collections.unmodifiableMap(new LinkedHashMap<>(state.properties));
        }
    }

    /**
     * Waits for any pending asynchronous write to complete and reports whether the last
     * persistence operation succeeded.
     *
     * @return {@code true} if the last write completed without error, {@code false} otherwise
     */
    public boolean flush() {
        try {
            state.executor.submit(() -> {
            }).get();

            return state.lastError == null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;

        } catch (ExecutionException | RejectedExecutionException e) {
            return false;
        }
    }

    /**
     * Removes all stored entries and clears the backing file.
     *
     * @return {@code true} if the operation succeeded, {@code false} otherwise
     */
    public boolean clearFile() {
        try {
            state.executor.submit(() -> {
                synchronized (state.lock) {
                    try {
                        state.properties.clear();
                        try (Writer writer = Files.newBufferedWriter(state.file)) {
                            writer.write("");
                        }

                        state.lastError = null;
                    } catch (IOException e) {
                        state.lastError = e;
                    }
                }
            }).get();

            return state.lastError == null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (ExecutionException | RejectedExecutionException e) {
            return false;
        }
    }

    /**
     * Checks whether the backing preferences file exists and can be read and parsed
     * as a valid properties file.
     *
     * @return {@code true} if the file can be read and parsed successfully,
     * {@code false} otherwise
     */
    public boolean checkHealth() {
        try (BufferedReader reader = Files.newBufferedReader(state.file)) {
            Properties properties = new Properties();
            properties.load(reader);

            return true;
        } catch (IOException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Creates a new editor for staging multiple changes to be applied atomically.
     *
     * @return a new {@code Editor} instance
     */
    public Editor edit() {
        return new Editor();
    }

    /**
     * A transactional editor that stages modifications to preferences and applies them
     * in a single batch.
     *
     * @author Mehdi Lavasani (zenDEv2)
     * @version 1.0
     * @since 25
     */
    public final class Editor {
        private final Map<String, String> changes;
        private final Set<String> removals;

        private boolean clear;

        private Editor() {
            changes = new LinkedHashMap<>();
            removals = new LinkedHashSet<>();
        }

        /**
         * Stages a string value for the given key.
         *
         * @param key   the key to set
         * @param value the string value to store
         * @return this editor instance
         */
        public Editor putString(String key, String value) {
            Objects.requireNonNull(key);
            Objects.requireNonNull(value);

            changes.put(key, value);
            removals.remove(key);

            return this;
        }

        /**
         * Stages a boolean value for the given key.
         *
         * @param key   the key to set
         * @param value the boolean value to store
         * @return this editor instance
         */
        public Editor putBoolean(String key, boolean value) {
            return putString(key, String.valueOf(value));
        }

        /**
         * Stages an integer value for the given key.
         *
         * @param key   the key to set
         * @param value the integer value to store
         * @return this editor instance
         */
        public Editor putInt(String key, int value) {
            return putString(key, String.valueOf(value));
        }

        /**
         * Stages a long value for the given key.
         *
         * @param key   the key to set
         * @param value the long value to store
         * @return this editor instance
         */
        public Editor putLong(String key, long value) {
            return putString(key, String.valueOf(value));
        }

        /**
         * Stages a float value for the given key.
         *
         * @param key   the key to set
         * @param value the float value to store
         * @return this editor instance
         */
        public Editor putFloat(String key, float value) {
            return putString(key, String.valueOf(value));
        }

        /**
         * Stages an object value for the given key, encoded using the configured codec.
         *
         * @param key   the key to set
         * @param value the object to encode and store
         * @return this editor instance
         */
        public Editor putObject(String key, Object value) {
            Objects.requireNonNull(value);
            return putString(key, codec.encode(value));
        }

        /**
         * Stages the removal of the given key.
         *
         * @param key the key to remove
         * @return this editor instance
         */
        public Editor remove(String key) {
            Objects.requireNonNull(key);

            changes.remove(key);
            removals.add(key);

            return this;
        }

        /**
         * Stages the removal of all existing entries.
         *
         * @return this editor instance
         */
        public Editor clear() {
            clear = true;

            changes.clear();
            removals.clear();

            return this;
        }

        /**
         * Applies all staged changes in a single batch and schedules an asynchronous
         * write to the backing file.
         *
         * @return {@code true} if the changes were applied and the write was scheduled,
         * {@code false} if the write could not be scheduled
         */
        public boolean apply() {
            Map<String, String> snapshot;

            synchronized (state.lock) {
                if (clear) {
                    state.properties.clear();
                }

                for (String key : removals) {
                    state.properties.remove(key);
                }

                state.properties.putAll(changes);
                snapshot = new LinkedHashMap<>(state.properties);
            }

            try {
                state.executor.execute(() -> state.save(snapshot));
                return true;
            } catch (RejectedExecutionException e) {
                return false;
            }
        }
    }

    private static final class SharedState {
        private final Path file;

        private final Object lock = new Object();
        private final Map<String, String> properties = new LinkedHashMap<>();

        private final ExecutorService executor =
                Executors.newSingleThreadExecutor(runnable -> {
                    Thread thread = new Thread(runnable, "Preferences-Writer");
                    thread.setDaemon(true);

                    return thread;
                });

        private volatile IOException lastError;

        private String escape(String value, boolean key) {
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);

                switch (c) {
                    case '\\' -> result.append("\\\\");
                    case '\t' -> result.append("\\t");
                    case '\n' -> result.append("\\n");
                    case '\r' -> result.append("\\r");
                    case '\f' -> result.append("\\f");

                    case ' ', '=', ':', '#', '!' -> {
                        if (key || i == 0) {
                            result.append('\\');
                        }
                        result.append(c);
                    }

                    default -> result.append(c);
                }
            }

            return result.toString();
        }

        private SharedState(Path file) throws IOException {
            this.file = file;

            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            if (Files.exists(file)) {
                load();
            }
        }

        private void load() throws IOException {
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                String line;

                while ((line = reader.readLine()) != null) {
                    if (line.isBlank() || line.startsWith("#") || line.startsWith("!")) {
                        continue;
                    }

                    Properties entry = new Properties();
                    entry.load(new StringReader(line));

                    for (String key : entry.stringPropertyNames()) {
                        properties.put(key, entry.getProperty(key));
                    }
                }
            }
        }

        private void save(Map<String, String> snapshot) {
            Path parent = file.getParent();
            Path temp = null;

            try {
                if (parent != null) {
                    Files.createDirectories(parent);
                }

                temp = Files.createTempFile(parent, "preferences-", ".tmp");

                try (Writer writer = Files.newBufferedWriter(temp)) {
                    for (Map.Entry<String, String> entry : snapshot.entrySet()) {
                        writer.write(escape(entry.getKey(), true));
                        writer.write("=");
                        writer.write(escape(entry.getValue(), false));
                        writer.write(System.lineSeparator());
                    }
                }

                try {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException e) {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
                }

                lastError = null;
            } catch (IOException e) {
                lastError = e;
            } finally {
                if (temp != null) {
                    try {
                        Files.deleteIfExists(temp);
                    } catch (IOException ignored) {
                    }
                }
            }
        }
    }
}