package com.example.booklibrary.service;

import com.example.booklibrary.model.Book;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    private static final String CSV_FILE_PATH = "books.csv";
    private static final String[] CSV_HEADER = {"id", "bookName", "author", "price"};

    public BookService() {
        initializeCsvFile();
    }

    private void initializeCsvFile() {
        File file = new File(CSV_FILE_PATH);
        if (!file.exists()) {
            try (CSVWriter writer = new CSVWriter(new FileWriter(CSV_FILE_PATH))) {
                writer.writeNext(CSV_HEADER);
            } catch (IOException e) {
                throw new RuntimeException("Error initializing CSV file", e);
            }
        }
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(CSV_FILE_PATH))) {
            String[] nextLine;
            boolean isHeader = true;
            while ((nextLine = reader.readNext()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                Book book = new Book(
                        Long.parseLong(nextLine[0]),
                        nextLine[1],
                        nextLine[2],
                        Double.parseDouble(nextLine[3])
                );
                books.add(book);
            }
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Error reading CSV file", e);
        }
        return books;
    }

    public Optional<Book> getBookById(Long id) {
        return getAllBooks().stream()
                .filter(book -> book.getId().equals(id))
                .findFirst();
    }

    public Book createBook(Book book) {
        List<Book> books = getAllBooks();
        Long newId = books.stream()
                .mapToLong(Book::getId)
                .max()
                .orElse(0L) + 1;
        book.setId(newId);
        books.add(book);
        saveAllBooks(books);
        return book;
    }

    public Optional<Book> updateBook(Long id, Book updatedBook) {
        List<Book> books = getAllBooks();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId().equals(id)) {
                updatedBook.setId(id);
                books.set(i, updatedBook);
                saveAllBooks(books);
                return Optional.of(updatedBook);
            }
        }
        return Optional.empty();
    }

    public boolean deleteBook(Long id) {
        List<Book> books = getAllBooks();
        boolean removed = books.removeIf(book -> book.getId().equals(id));
        if (removed) {
            saveAllBooks(books);
        }
        return removed;
    }

    private void saveAllBooks(List<Book> books) {
        try (CSVWriter writer = new CSVWriter(new FileWriter(CSV_FILE_PATH))) {
            writer.writeNext(CSV_HEADER);
            for (Book book : books) {
                String[] record = {
                        book.getId().toString(),
                        book.getBookName(),
                        book.getAuthor(),
                        book.getPrice() != null ? book.getPrice().toString():new String("0.0")
                };
                writer.writeNext(record);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error writing to CSV file", e);
        }
    }
}
