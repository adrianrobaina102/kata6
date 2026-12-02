package software.ulpgc.katas.infrastructure.adapters;

import com.google.gson.Gson;
import software.ulpgc.katas.architecture.model.Book;
import software.ulpgc.katas.architecture.ports.BookStore;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JsonBookStore implements BookStore {
    private final File path;
    private final Gson gson;
    public JsonBookStore(File path, Gson gson) {
        this.path = path;
        this.gson = gson;
    }

    @Override
    public List<Book> loadAll()  {
        if (!path.exists()) return List.of();
        try (Reader reader = Files.newBufferedReader(path.toPath())) {
            Book[] books = gson.fromJson(reader, Book[].class);
            return books != null ? List.of(books) : List.of();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Book load(int id) {
        try {
            return loadAll().stream()
                    .filter(p -> p.id() == id)
                    .findFirst()
                    .orElse(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Book> loadByAuthor(String author) {
        try {
            return loadAll().stream()
                    .filter(p -> p.author().equals(author))
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void store(Book book) {
        store(List.of(book));
    }

    @Override
    public void store(List<Book> books) {
        try {
            ArrayList<Book> books1 = new ArrayList<>(loadAll());
            books1.addAll(books);
            save(books1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    private void save(List<Book> book) {
        try (FileWriter fw = new FileWriter(path)) {
            fw.write(gson.toJson(book));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() throws Exception {

    }
}
