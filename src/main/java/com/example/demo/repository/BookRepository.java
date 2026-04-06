package com.example.demo.repository;

import com.example.demo.model.Book;
import com.example.demo.model.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Tìm sách theo trạng thái còn/có thể mượn
    List<Book> findByAvailable(boolean available);

    // Tìm kiếm không phân trang (dùng cho form add/edit)
    List<Book> findByTitleContainingIgnoreCase(String keyword);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);

    // Tìm kiếm có phân trang (dùng cho danh sách lớn, form delete, tìm kiếm)
    Page<Book> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);
    Page<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author, Pageable pageable);

    // Tìm tất cả sách có số lượng > 0 (vẫn còn trong thư viện) - không phân trang
    @Query("SELECT b FROM Book b WHERE b.quantity > 0")
    List<Book> findBooksInStock();

    // Tìm sách còn trong kho theo phân trang và sắp xếp
    Page<Book> findByQuantityGreaterThan(int quantity, Pageable pageable);

    // Tìm sách theo danh mục (không phân trang)
    List<Book> findByCategory(Category category);

    // Tìm sách theo danh mục (có phân trang)
    Page<Book> findByCategory(Category category, Pageable pageable);
    @Query("SELECT b FROM Book b WHERE " +
    	       "(:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
    	       "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
    	       "(:categoryId IS NULL OR b.category.id = :categoryId)")
    	Page<Book> searchBooksForDelete(String keyword, String author, Long categoryId, Pageable pageable);
}
