package util;

import java.util.List;

public final class MovieGenres {
    public static final String ALL_FILTER = "All";

    public static final List<String> BROWSE_FILTERS =
            List.of(ALL_FILTER, "Action", "Sci-Fi", "Comedy", "Romance", "Drama");

    // “All” is a browse filter, not a movie genre.
    public static final List<String> MOVIE_GENRES =
            BROWSE_FILTERS.subList(1, BROWSE_FILTERS.size());

    private MovieGenres() {
    }
}