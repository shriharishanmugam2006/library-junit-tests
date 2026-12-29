package edvyro.library;

import java.util.List;

/** What load() found: the good books, and one warning per problem. */
public record LoadResult(List<Book> books, List<String> warnings) {
}
