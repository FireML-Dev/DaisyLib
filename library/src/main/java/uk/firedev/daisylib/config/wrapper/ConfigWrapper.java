package uk.firedev.daisylib.config.wrapper;

import org.checkerframework.checker.units.qual.C;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import uk.firedev.daisylib.messages.message.Message;

import java.util.List;
import java.util.Map;
import java.util.Set;

@NullMarked
public interface ConfigWrapper<T> {

    @Nullable Object getObject(String path);

    Object getObject(String path, Object def);

    @Nullable String getString(String path);

    String getString(String path, String def);

    @Unmodifiable
    <R> List<R> getList(String path, Class<R> clazz);

    @Unmodifiable
    <R> List<R> getList(String path, Class<R> clazz, List<R> def);

    @Unmodifiable
    List<String> getStringList(String path);

    @Unmodifiable
    List<String> getStringList(String path, List<String> def);

    boolean isList(String path);

    @Unmodifiable
    List<Map<?, ?>> getMapList(String path);

    @Unmodifiable
    List<Map<?, ?>> getMapList(String path, List<Map<?, ?>> def);

    Set<String> getKeys(boolean deep);

    @Nullable Number getNumber(String path);

    Number getNumber(String path, Number def);

    @Nullable Message<?, ?> getMessage(String path);

    Message<?, ?> getMessage(String path, Object def);

    void save();

    void set(String path, Object value);

    void remove(String path);

    void move(String path, String otherPath);

    void copy(String path, String otherPath);

    @Nullable ConfigWrapper<T> getSection(String path);

    ConfigWrapper<T> getOrCreateSection(String path);

    T getConfig();

}
