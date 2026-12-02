package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.model.Book;

import java.util.List;

public interface BookStore extends AutoCloseable{
    List<Book> loadAll();
    Book load(int id);
    List<Book> loadByAuthor(String author);
    void store(Book book);
    void store(List<Book> books);
}
