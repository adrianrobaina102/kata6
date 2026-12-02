package software.ulpgc.katas.architecture.ports;

import software.ulpgc.katas.architecture.model.Movie;

import java.util.List;

public interface MovieStore extends AutoCloseable{
    List<Movie> loadAll();
    Movie load(int id);
    List<Movie> loadByGenre(String genre);
    void store(Movie movie);
    void store(List<Movie> movies);
}
