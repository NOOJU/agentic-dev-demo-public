package kr.elice.library.springboot;

import java.util.List;
import kr.elice.library.api.BookService;
import kr.elice.library.domain.Book;
import kr.elice.library.domain.LibraryException;
import kr.elice.library.store.BookStore;
import org.springframework.stereotype.Service;

@Service
public class NewBookService implements BookService {

    private final BookStore store;

    public NewBookService(BookStore store) {
        this.store = store;
    }

    @Override
    public Book register(String title) {
        return store.save(new Book(store.nextId(), title));
    }

    @Override
    public Book get(String id) {
        return store.find(id).orElseThrow(() ->
                new LibraryException(LibraryException.Code.NOT_FOUND, "도서를 찾을 수 없습니다: " + id));
    }

    @Override
    public List<Book> list() {
        return store.all();
    }
}
