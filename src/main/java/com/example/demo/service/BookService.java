package com.example.demo.service;

import com.example.demo.model.Book;
import com.example.demo.model.Category;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BorrowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowRepository borrowRepository;

    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElse(null);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Page<Book> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public List<Book> searchByTitle(String keyword) {
        return bookRepository.findByTitleContainingIgnoreCase(keyword);
    }

    public Page<Book> searchByTitle(String keyword, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(keyword, pageable);
    }

    public List<Book> searchByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    public Page<Book> searchByAuthor(String author, Pageable pageable) {
        return bookRepository.findByAuthorContainingIgnoreCase(author, pageable);
    }

    public void saveBook(Book book) {
        book.setAvailable(book.getQuantity() > 0);
        bookRepository.save(book);
    }

    public boolean updateBook(Book updatedBook) {
        Optional<Book> existingBook = bookRepository.findById(updatedBook.getId());
        if (existingBook.isPresent()) {
            saveBook(updatedBook);
            return true;
        }
        return false;
    }

    // Sửa lại để luôn an toàn, không bao giờ trang trắng
    public boolean deleteBook(Long id) {
        try {
            // Kiểm tra có borrow liên quan không
            if (borrowRepository.existsByBookId(id)) {
                return false;
            }
            bookRepository.deleteById(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Lấy sách phân trang cho trang admin/home
    public Page<Book> getBooksPage(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    // Lấy sách theo danh mục (không phân trang)
    public List<Book> findByCategory(Category category) {
        return bookRepository.findByCategory(category);
    }

    // Lấy sách theo danh mục có phân trang
    public Page<Book> findByCategory(Category category, Pageable pageable) {
        return bookRepository.findByCategory(category, pageable);
    }
    public Page<Book> searchBooksForDelete(String keyword, String author, Long categoryId, Pageable pageable) {
        // Nếu tất cả điều kiện tìm kiếm đều rỗng, trả về toàn bộ sách
        if ((keyword == null || keyword.isEmpty()) &&
            (author == null || author.isEmpty()) &&
            categoryId == null) {
            return bookRepository.findAll(pageable);
        }

        return bookRepository.searchBooksForDelete(keyword, author, categoryId, pageable);
    }


}
